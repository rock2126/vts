package org.trade.core.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.dto.LpCallbackDTO;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.BookType;
import org.trade.core.enums.LpStatus;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;
import org.trade.market.vo.HedgeOrderVO;

import java.math.BigDecimal;
import java.util.List;

/** Internal fills and close allocations are recorded in the same transaction as the position. */
@Service
@Slf4j
@RequiredArgsConstructor
public class HedgeFillLedger {
    private final JdbcTemplate db;
    private static final int MAX_CLOSE_REPLACEMENTS = 1;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(TradeRecordsEntity fill, BookType book, String configuredSource, Integer contractSize) {
        if (fill.getTradingVolume().signum() <= 0) return;
        if (db.update("INSERT IGNORE INTO trade_hedge_fill(fill_id,position_id,order_id) VALUES(?,?,?)",
                fill.getId(), fill.getBagOrderId(), fill.getOrderId()) == 0) return;
        if (fill.getInOut() == TradeType.IN) {
            String openingSource = book == BookType.A_BOOK ? configuredSource : null;
            if (book == BookType.A_BOOK && (openingSource == null || openingSource.isBlank())) {
                throw new IllegalStateException("Missing LP route for A-Book opening fill " + fill.getId());
            }
            db.update("INSERT INTO trade_hedge_lot(fill_id,position_id,open_side,source_code,contract_size,lots) VALUES(?,?,?,?,?,?)",
                fill.getId(),fill.getBagOrderId(),fill.getBuySell().name(),openingSource,contractSize,fill.getTradingVolume());
            if (openingSource != null) {
                insertLeg(fill.getId(),fill.getId(),fill.getOrderId(),true,fill.getSymbol(),fill.getBuySell().name(),
                    openingSource,contractSize,fill.getStartPrice(),fill.getTradingVolume());
            }
            return;
        }
        if (fill.getInOut() != TradeType.OUT) throw new IllegalArgumentException("Unexpected internal fill direction");
        String openSide = fill.getBuySell() == TradeDirection.BUY ? "SELL" : "BUY";
        BigDecimal remaining = fill.getTradingVolume();
        var lots = db.queryForList("SELECT fill_id,lots,closed_internal,source_code FROM trade_hedge_lot " +
            "WHERE position_id=? AND open_side=? AND closed_internal<lots ORDER BY fill_id FOR UPDATE",fill.getBagOrderId(),openSide);
        for (var lot : lots) {
            long id = ((Number)lot.get("fill_id")).longValue();
            BigDecimal take = remaining.min(((BigDecimal)lot.get("lots")).subtract((BigDecimal)lot.get("closed_internal")));
            db.update("UPDATE trade_hedge_lot SET closed_internal=closed_internal+? WHERE fill_id=?",take,id);
            if (lot.get("source_code") != null) {
                db.update("INSERT INTO trade_hedge_allocation(lot_id,close_fill_id,close_order_id,lots,price) VALUES(?,?,?,?,?)",
                    id,fill.getId(),fill.getOrderId(),take,fill.getTradePrice());
                planCloses(id);
            }
            remaining = remaining.subtract(take);
            if (remaining.signum() == 0) break;
        }
        if (remaining.signum() > 0) log.warn("Position {} close fill {} has {} lots without a recorded opening allocation",fill.getBagOrderId(),fill.getId(),remaining);
    }

    // Caller holds the opening lot lock. Each planned close reserves its volume before any FIX send.
    private void planCloses(long lotId) {
        var open = db.queryForMap("SELECT filled,symbol,side,source_code,contract_size FROM trade_hedge_leg WHERE lot_id=? AND opening=1 FOR UPDATE",lotId);
        BigDecimal available = (BigDecimal)open.get("filled");
        BigDecimal unallocated = available;
        var reservations = db.queryForList("SELECT fill_id,lots,filled,state FROM trade_hedge_leg WHERE lot_id=? AND opening=0 FOR UPDATE",lotId);
        var reserved = new java.util.HashMap<Long,BigDecimal>();
        var failedAttempts = new java.util.HashMap<Long,Integer>();
        for (var leg : reservations) {
            long fill = ((Number)leg.get("fill_id")).longValue();
            int state = ((Number)leg.get("state")).intValue();
            boolean terminal = state==2 || state==3 || state==6 || state==8;
            BigDecimal requested = (BigDecimal)leg.get("lots");
            BigDecimal lots = terminal ? (BigDecimal)leg.get("filled") : requested;
            if (terminal && lots.compareTo(requested)<0) failedAttempts.merge(fill,1,Integer::sum);
            reserved.merge(fill,lots,BigDecimal::add);
            available = available.subtract(lots);
        }
        for (var a : db.queryForList("SELECT close_fill_id,close_order_id,lots,price FROM trade_hedge_allocation WHERE lot_id=? ORDER BY close_fill_id FOR UPDATE",lotId)) {
            if (available.signum() <= 0) break;
            long fill = ((Number)a.get("close_fill_id")).longValue();
            BigDecimal entitlement = unallocated.min((BigDecimal)a.get("lots"));
            unallocated = unallocated.subtract(entitlement);
            BigDecimal qty = available.min(entitlement.subtract(reserved.getOrDefault(fill,BigDecimal.ZERO)));
            if (qty.signum() <= 0) continue;
            if (failedAttempts.getOrDefault(fill,0)>MAX_CLOSE_REPLACEMENTS) {
                log.error("LP close requires reconciliation lot={} closeFill={} unfilledLots={}",lotId,fill,qty);
                continue;
            }
            insertLeg(lotId,fill,((Number)a.get("close_order_id")).longValue(),false,(String)open.get("symbol"),
                "BUY".equals(open.get("side")) ? "SELL" : "BUY",(String)open.get("source_code"),
                (Integer)open.get("contract_size"),(BigDecimal)a.get("price"),qty);
            available = available.subtract(qty);
        }
    }

    private void insertLeg(long lot,long fill,long order,boolean opening,String symbol,String side,String source,Integer size,BigDecimal price,BigDecimal qty) {
        db.update("INSERT INTO trade_hedge_leg(id,lot_id,fill_id,order_id,opening,symbol,side,source_code,contract_size,price,lots) VALUES(?,?,?,?,?,?,?,?,?,?,?)",
            IdWorker.getId(),lot,fill,order,opening,symbol,side,source,size,price,qty);
        db.update("UPDATE trade_orders SET lp_name=CASE WHEN lp_name IS NULL OR lp_name=? THEN ? ELSE 'MULTIPLE' END, hedge_status=7 WHERE id=?",source,source,order);
    }

    public List<Long> ready() {
        return db.queryForList("SELECT id FROM trade_hedge_leg WHERE state=0 ORDER BY id LIMIT 32",Long.class);
    }

    @Transactional
    public HedgeOrderVO claim(long id) {
        if (db.update("UPDATE trade_hedge_leg SET state=7 WHERE id=? AND state=0",id) == 0) return null;
        return db.queryForObject("SELECT * FROM trade_hedge_leg WHERE id=?",(rs,n)-> {
            HedgeOrderVO vo = new HedgeOrderVO();
            vo.setLegId(id);
            vo.setOrderId(rs.getLong("order_id"));
            vo.setSymbol(rs.getString("symbol"));
            vo.setBuySell(rs.getString("side"));
            vo.setQuoteSourceCode(rs.getString("source_code"));
            vo.setPrice(rs.getBigDecimal("price"));
            vo.setQty(rs.getBigDecimal("lots"));
            vo.setContractSize(rs.getObject("contract_size",Integer.class));
            return vo;
        },id);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void sent(long id,long orderId) {
        if (db.update("UPDATE trade_hedge_leg SET state=1 WHERE id=? AND state=7",id)>0) summarize(orderId);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean acknowledge(long id,LpCallbackDTO report) {
        var rows = db.queryForList("SELECT lot_id FROM trade_hedge_leg WHERE id=? AND source_code=?",id,report.getQuoteSourceCode());
        if (rows.size()!=1) return false;
        long lot = ((Number)rows.get(0).get("lot_id")).longValue();
        db.queryForObject("SELECT fill_id FROM trade_hedge_lot WHERE fill_id=? FOR UPDATE",Long.class,lot);
        var leg = db.queryForMap("SELECT state,order_id,lots,filled,opening,contract_size FROM trade_hedge_leg WHERE id=? FOR UPDATE",id);
        long order = ((Number)leg.get("order_id")).longValue();
        if (report.getOrderId()!=null && report.getOrderId()!=order) return false;
        int state = ((Number)leg.get("state")).intValue();
        if (state!=1 && state!=4 && state!=7) return state!=0;
        int next = report.getLpStatus();
        if (next==5) {
            db.update("UPDATE trade_hedge_leg SET raw_report=? WHERE id=?",report.getRawResponse(),id);
            return true;
        }
        if (next!=2 && next!=3 && next!=4 && next!=6 && next!=8) return false;
        BigDecimal qty=(BigDecimal)leg.get("lots"), previous=(BigDecimal)leg.get("filled"), filled=report.getCumulativeQty();
        if (filled!=null && report.isBaseUnits()) filled=filled.divide(BigDecimal.valueOf(((Number)leg.get("contract_size")).longValue()),10,java.math.RoundingMode.UNNECESSARY);
        if (filled==null || filled.signum()<0 || filled.compareTo(qty)>0 || (next==2 && filled.compareTo(qty)!=0)) return false;
        if (filled.compareTo(previous)<0) return next==4;
        db.update("UPDATE trade_hedge_leg SET state=?,filled=?,lp_order_id=COALESCE(?,lp_order_id),exec_price=COALESCE(?,exec_price),raw_report=? WHERE id=?",
            next,filled,report.getLpOrderId(),report.getExecPrice(),report.getRawResponse(),id);
        boolean opening = ((Number)leg.get("opening")).intValue()==1;
        if ((opening && filled.compareTo(previous)>0) || (!opening && (next==3 || next==6 || next==8))) planCloses(lot);
        db.update("UPDATE trade_orders SET lp_order_id=COALESCE(?,lp_order_id),lp_exec_price=COALESCE(?,lp_exec_price),lp_response=? WHERE id=?",
            report.getLpOrderId(),report.getExecPrice(),report.getRawResponse(),order);
        summarize(order);
        return true;
    }

    private void summarize(long order) {
        db.queryForObject("SELECT id FROM trade_orders WHERE id=? FOR UPDATE",Long.class,order);
        var legs = db.queryForList("SELECT state,filled,lots,opening FROM trade_hedge_leg WHERE order_id=?",order);
        boolean unknown=false, live=false, rejected=false;
        BigDecimal filled=BigDecimal.ZERO, target=BigDecimal.ZERO;
        for (var leg : legs) {
            int state=((Number)leg.get("state")).intValue();
            unknown |= state==0 || state==7;
            live |= state==1 || state==4;
            rejected |= state==3;
            filled=filled.add((BigDecimal)leg.get("filled"));
            if (((Number)leg.get("opening")).intValue()==1) target=target.add((BigDecimal)leg.get("lots"));
        }
        // An unhedged portion of an internal opening is never a target for an LP close.
        target=target.add(db.queryForObject("SELECT COALESCE(SUM(LEAST(a.lots,GREATEST(0,o.filled-" +
            "(SELECT COALESCE(SUM(prev.lots),0) FROM trade_hedge_allocation prev WHERE prev.lot_id=a.lot_id AND prev.close_fill_id<a.close_fill_id)))),0) " +
            "FROM trade_hedge_allocation a JOIN trade_hedge_leg o ON o.lot_id=a.lot_id AND o.opening=1 WHERE a.close_order_id=?",BigDecimal.class,order));
        LpStatus summary;
        if (unknown) summary=LpStatus.UNCONFIRMED;
        else if (live) summary=filled.signum()>0 ? LpStatus.PARTIAL : LpStatus.SENT;
        else if (filled.signum()==0) summary=rejected ? LpStatus.REJECTED : LpStatus.CANCELED;
        else summary=filled.compareTo(target)==0 ? LpStatus.FILLED : LpStatus.PARTIAL_CLOSED;
        db.update("UPDATE trade_orders SET hedge_status=? WHERE id=?",summary.getCode(),order);
    }
}
