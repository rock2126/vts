package org.trade.core.service;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.trade.core.dto.LpCallbackDTO;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.TradeType;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HedgeFillLedgerTest {
    JdbcTemplate db;
    TransactionTemplate tx;
    HedgeFillLedger ledger;

    @BeforeEach void setup() throws Exception {
        var ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        db = new JdbcTemplate(ds);
        tx = new TransactionTemplate(new DataSourceTransactionManager(ds));
        ledger = new HedgeFillLedger(db);
        String ddl = Files.readString(Path.of("../../deploy/sql/20261202_hedge_fill_ledger.sql"));
        for (String sql : ddl.split(";")) if (!sql.isBlank()) db.execute(sql);
        db.execute("CREATE TABLE trade_orders(id BIGINT PRIMARY KEY,lp_name VARCHAR,hedge_status INT,lp_order_id VARCHAR,lp_exec_price DECIMAL(30,10),lp_response TEXT)");
        db.update("INSERT INTO trade_orders(id) VALUES(11),(12)");
    }

    void fill(long id, long order, TradeType type, String lots, String source) {
        var f = new TradeRecordsEntity();
        f.setId(id); f.setOrderId(order); f.setBagOrderId(100L); f.setSymbol("EURUSD");
        f.setInOut(type); f.setBuySell(type == TradeType.IN ? TradeDirection.BUY : TradeDirection.SELL);
        f.setTradingVolume(new BigDecimal(lots)); f.setStartPrice(BigDecimal.ONE); f.setTradePrice(BigDecimal.ONE);
        tx.executeWithoutResult(s -> ledger.record(f,source,100000));
    }

    void report(long id,int status,String units) {
        var r = new LpCallbackDTO();
        r.setQuoteSourceCode("oz"); r.setCumulativeQty(new BigDecimal(units)); r.setBaseUnits(true); r.setLpStatus(status);
        assertEquals(Boolean.TRUE,tx.execute(s -> ledger.acknowledge(id,r)));
    }

    @Test void pendingFillsAndReplay() {
        assertTrue(ledger.ready().isEmpty());
        fill(101,11,TradeType.IN,"0.3","oz");
        fill(102,11,TradeType.IN,"0.2","oz");
        fill(101,11,TradeType.IN,"0.3","oz");
        assertEquals(2,ledger.ready().size());
        assertEquals(0,db.queryForObject("SELECT SUM(lots) FROM trade_hedge_leg",BigDecimal.class).compareTo(new BigDecimal("0.5")));
        var id=ledger.ready().get(0);
        assertNotNull(ledger.claim(id));
        assertNull(ledger.claim(id));
    }

    @Test void closeBeforeLatePartialFillUsesOriginalLpAndCapsTotalVolume() {
        fill(101,11,TradeType.IN,"1","oz");
        long openId=ledger.ready().get(0);
        ledger.claim(openId);
        fill(102,12,TradeType.OUT,"1","other-lp");
        assertTrue(ledger.ready().isEmpty());
        report(openId,4,"40000");
        report(openId,4,"40000");
        fill(102,12,TradeType.OUT,"1",null);
        assertEquals(1,ledger.ready().size());
        long closeId=ledger.ready().get(0);
        var close=ledger.claim(closeId);
        assertEquals("oz",close.getQuoteSourceCode());
        assertEquals("SELL",close.getBuySell());
        assertEquals(0,new BigDecimal("0.4").compareTo(close.getQty()));
        report(closeId,2,"40000");
        report(openId,8,"40000");
        assertTrue(ledger.ready().isEmpty());
        assertEquals(0,db.queryForObject("SELECT SUM(CASE WHEN opening=1 THEN filled ELSE -filled END) FROM trade_hedge_leg",BigDecimal.class).signum());
    }

    @Test void closeOfBBookOpeningDoesNotCreateLpOrderAfterRouteChange() {
        fill(101,11,TradeType.IN,"1",null);
        fill(102,12,TradeType.OUT,"1","oz");
        assertTrue(ledger.ready().isEmpty());
    }

    @Test void laterOpeningReportsOnlyAllocateNewlyConfirmedLots() {
        fill(101,11,TradeType.IN,"1","oz");
        long open=ledger.ready().get(0);
        ledger.claim(open);
        report(open,4,"20000");
        fill(102,12,TradeType.OUT,"0.75",null);
        long first=ledger.ready().get(0);
        assertEquals(0,new BigDecimal("0.2").compareTo(ledger.claim(first).getQty()));
        report(open,2,"100000");
        report(open,2,"100000");
        assertEquals(1,ledger.ready().size());
        assertEquals(0,new BigDecimal("0.55").compareTo(ledger.claim(ledger.ready().get(0)).getQty()));
    }

    @Test void rollbackDiscardsPendingHedge() {
        tx.executeWithoutResult(s -> {
            fill(101,11,TradeType.IN,"1","oz");
            s.setRollbackOnly();
        });
        assertTrue(ledger.ready().isEmpty());
        assertEquals(0,db.queryForObject("SELECT COUNT(*) FROM trade_hedge_fill",Integer.class));
    }
}
