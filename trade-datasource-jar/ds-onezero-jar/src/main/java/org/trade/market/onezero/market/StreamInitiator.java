package org.trade.market.onezero.market;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.onezero.cron.OnezeroReconnectCron;
import org.trade.market.service.IMarketService;
import org.trade.market.service.ILpResultListener;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
import quickfix.Message;
import quickfix.MessageCracker;
import quickfix.*;
import quickfix.field.*;
import quickfix.fix44.*;
import quickfix.fix44.MarketDataRequestReject;
import quickfix.fix44.QuoteCancel;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * OneZero FIX 4.4 Taker API - StreamInitiator
 *
 * OZ 使用标准 FIX 行情消息（区别于 PrimeXM 的 MassQuote 35=i）：
 *   全量快照: MarketDataSnapshotFullRefresh (35=W)
 *   增量更新: MarketDataIncrementalRefresh (35=X) — MDUpdateAction 0=New/1=Change/2=Delete
 *
 * 订阅格式（OZ 规范要求 NoMDEntryTypes=2，必须包含 Bid 和 Offer）
 */
@Slf4j
public class StreamInitiator extends MessageCracker implements Application {

    private final String datasource;
    private final String fixUsername;
    private final String fixPassword;
    private final String sender;
    private final String target;
    private SessionID sessionId = null;
    private int id = 1;
    /** Symbols permanently denied by OZ (insufficient permissions) — skipped for re-subscription this session */
    private final Set<String> denied = ConcurrentHashMap.newKeySet();

	/** A-Book: ClOrdID sequence counter */
	private final AtomicLong clOrdSeq = new AtomicLong(System.currentTimeMillis());
	/** A-Book: map clOrdId → trade-core orderId (for ExecutionReport callback) */
	public final ConcurrentHashMap<String, Long> clOrdToOrderId = new ConcurrentHashMap<>();
	/** A-Book: map clOrdId → original HedgeOrderVO (for PartialFill resend) */
	public final ConcurrentHashMap<String, HedgeOrderVO> clOrdToVO = new ConcurrentHashMap<>();
	/** A-Book: map orderId → current clOrdId (reverse lookup for cancel) */
	public final ConcurrentHashMap<Long, String> orderIdToClOrdId = new ConcurrentHashMap<>();

    public StreamInitiator(String datasource, String fixUsername, String fixPassword, String sender, String target) {
        super();
        this.datasource = datasource;
        this.fixUsername = fixUsername;
        this.fixPassword = fixPassword;
        this.sender = sender;
        this.target = target;
    }

    @Override
    public void onCreate(final SessionID sessionID) {
        log.info("OneZero Session created: {}", sessionID);
    }

    @Override
    public void onLogon(final SessionID sessionID) {
        log.info("OneZero Login: {}", sessionID);
        sessionId = sessionID;
        // 登录后自动查询 LP 可交易品种列表
        requestSecurityList();
    }

    @Override
    public void onLogout(final SessionID sessionID) {
        log.info("OneZero Logout: {}", sessionID);
    }

    @Override
    public void toAdmin(final Message message, final SessionID sessionID) {
        try {
            if (message.getHeader().getField(new MsgType()).getValue().equals(MsgType.LOGON)) {
                message.setField(new Username(fixUsername));
                message.setField(new Password(fixPassword));
                message.setField(new ResetSeqNumFlag(true));
                log.info("OneZero Attempting Login: {}", message);
            }
        } catch (Exception e) {
            log.error("toAdmin exception: ", e);
        }
    }

    @Override
    public void fromAdmin(final Message message, final SessionID sessionID) {
        log.info("OneZero FromAdmin: {}", message);
        // Update syncTimeMap on any admin message (Heartbeat/TestRequest/Logon/Logout).
        // Critical for trade-only sessions (e.g. onezero5, symbols=null) that never receive
        // market data (35=W/35=X), so the reconnect cron does not falsely force-disconnect them.
        OnezeroReconnectCron.syncTimeMap.put(datasource, System.currentTimeMillis());
    }

    @Override
    public void toApp(final Message message, final SessionID sessionID) {
    }

    @Override
    public void fromApp(final Message message, final SessionID sessionID) {
        try {
            crack(message, sessionID);
        } catch (Exception e) {
            log.error("fromApp exception: ", e);
        }
    }

    public void send(final Message message, final SessionID sessionID) {
        Session.lookupSession(sessionID).send(message);
    }

    public void send(final Message message) {
        send(message, sessionId);
    }

    public SessionID getSessionId() {
        return sessionId;
    }

    @Override
    public void crack(Message message, SessionID sessionID)
            throws UnsupportedMessageType, FieldNotFound, IncorrectTagValue {
        String type = message.getHeader().getString(MsgType.FIELD);
        if (type.equals(MarketDataSnapshotFullRefresh.MSGTYPE)) {
            onMessage((MarketDataSnapshotFullRefresh) message, sessionID);
        } else if (type.equals(MarketDataIncrementalRefresh.MSGTYPE)) {
            onMessage((MarketDataIncrementalRefresh) message, sessionID);
        } else if (type.equals(MarketDataRequestReject.MSGTYPE)) {
            onMessage((MarketDataRequestReject) message, sessionID);
        } else if (type.equals(QuoteCancel.MSGTYPE)) {
            onMessage((QuoteCancel) message, sessionID);
        } else if (type.equals(ExecutionReport.MSGTYPE)) {
            onMessage((ExecutionReport) message, sessionID);
        } else if (type.equals(OrderCancelReject.MSGTYPE)) {
            onMessage((OrderCancelReject) message, sessionID);
        } else if (type.equals(SecurityList.MSGTYPE)) {
            onMessage((SecurityList) message, sessionID);
        } else if (type.equals(Logon.MSGTYPE)) {
            onMessage((Logon) message, sessionID);
        } else if (type.equals(Logout.MSGTYPE)) {
            onMessage((Logout) message, sessionID);
        } else {
            onMessage(message, sessionID);
        }
    }

    public void onMessage(Logon message, SessionID sessionID) {
        log.info("OneZero Logon response: {}", message);
    }

    public void onMessage(Logout message, SessionID sessionID) {
        log.info("OneZero Logout response: {}", message);
    }

    /**
     * 行情数据请求拒绝（35=Y）
     * OZ 拒绝订阅时回送：品种无效、重复 MDReqID 或权限不足（reason=3）
     * 对权限不足的品种加入 denied 黑名单，本 session 不再重订阅
     */
    public void onMessage(MarketDataRequestReject message, SessionID sessionID) {
        try {
            String mdReqId = message.isSetMDReqID() ? message.getMDReqID().getValue() : "unknown";
            String text    = message.isSetText()    ? message.getText().getValue()    : "";
            char mdReqRejReason = message.isSetMDReqRejReason() ? message.getMDReqRejReason().getValue() : '\0';
            log.warn("OneZero [{}] MarketDataRequestReject (35=Y): MDReqID={} reason={} text={}",
                datasource, mdReqId, mdReqRejReason, text);
            // Blacklist symbols with insufficient permissions:
            // OZ reason=3 (INSUFFICIENT_PERMISSIONS) or text keywords (fallback for non-standard rejections)
            String lower = text.toLowerCase();
            if (mdReqRejReason == '3'
                    || lower.contains("insufficient") || lower.contains("not authorized") || lower.contains("permission")) {
                // MDReqID format is "{symbol}-{id}" — extract symbol
                int dash = mdReqId.lastIndexOf('-');
                if (dash > 0) {
                    String sym = mdReqId.substring(0, dash);
                    if (denied.add(sym)) {
                        log.warn("OneZero [{}] symbol {} blacklisted — OZ denied permissions, skipping this session", datasource, sym);
                    }
                }
                // Also parse text: "Insufficient permissions for symbol: XXX"
                if (text.contains("symbol:")) {
                    String sym = text.substring(text.indexOf("symbol:") + 7).trim();
                    if (!sym.isEmpty() && denied.add(sym)) {
                        log.warn("OneZero [{}] symbol {} blacklisted (from text) — OZ denied permissions", datasource, sym);
                    }
                }
            }
        } catch (Exception e) {
            log.error("OneZero MarketDataRequestReject parse error: {}", e.getMessage());
        }
    }

    /**
     * 报价取消（35=Z）
     * OZ 主动撤销已发布报价时发送：
     *   QuoteCancelType=4：取消全部报价 → 清空全部 book
     *   QuoteCancelType=1：取消指定品种 → 清空对应品种 book
     */
    public void onMessage(QuoteCancel message, SessionID sessionID) {
        try {
            int cancelType = message.isSetQuoteCancelType() ? message.getQuoteCancelType().getValue() : -1;
            if (cancelType == 4) {
                // Cancel All — clear entire order book
                MarketBookInfo.bidBookMap.clear();
                MarketBookInfo.askBookMap.clear();
                log.warn("OneZero [{}] QuoteCancel (35=Z): CancelAll — book cleared", datasource);
            } else if (cancelType == 1) {
                // Cancel By Symbol
                List<Group> entries = message.getGroups(NoQuoteEntries.FIELD);
                for (Group g : entries) {
                    if (g.isSetField(Symbol.FIELD)) {
                        String sym = g.getString(Symbol.FIELD);
                        MarketBookInfo.bidBookMap.remove(sym);
                        MarketBookInfo.askBookMap.remove(sym);
                        log.warn("OneZero [{}] QuoteCancel (35=Z): cleared book for {}", datasource, sym);
                    }
                }
            } else {
                log.warn("OneZero [{}] QuoteCancel (35=Z) unrecognised type={}: {}", datasource, cancelType, message);
            }
        } catch (Exception e) {
            log.error("OneZero QuoteCancel parse error: {}", e.getMessage());
        }
    }

    /**
     * 全量刷新 MarketDataSnapshotFullRefresh (35=W)
     *
     * OZ 规范字段：
     *   <55>  Symbol       -- 品种
     *   <268> NoMDEntries  -- 条目数
     *   <269> MDEntryType  -- 0=Bid / 1=Offer / 2=Trade（跳过 Trade）
     *   <270> MDEntryPx    -- 价格
     *   <271> MDEntrySize  -- 数量
     *   <299> QuoteEntryID -- 条目唯一 ID（String，MDEntryType=0/1 时必填）
     */
    public void onMessage(MarketDataSnapshotFullRefresh message, SessionID sessionID) {
        try {
            LocalDateTime sendingTime = null;
            if (message.getHeader().isSetField(52)) sendingTime = message.getHeader().getUtcTimeStamp(52);
            String symbol = message.isSetSymbol() ? message.getSymbol().getValue() : null;
            if (symbol == null || sendingTime == null) return;

            ConcurrentHashMap<String, DepthDataDTO> newBids = new ConcurrentHashMap<>();
            ConcurrentHashMap<String, DepthDataDTO> newAsks = new ConcurrentHashMap<>();

            if (message.isSetNoMDEntries()) {
                List<Group> groups = message.getGroups(268);
                int fallback = 0;
                for (Group group : groups) {
                    char entryType = group.getChar(MDEntryType.FIELD); // MDEntryType
                    if (entryType != MDEntryType.BID && entryType != MDEntryType.OFFER) continue; // skip Trade
                    BigDecimal price = group.isSetField(270) ? group.getDecimal(270) : null;
                    BigDecimal size  = group.isSetField(271) ? group.getDecimal(271) : BigDecimal.ZERO;
                    if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) continue;
                    // QuoteEntryID <299>: unique entry ID (MDEntryType 0/1 required per spec)
                    String entryId = group.isSetField(299) ? group.getString(299) : String.valueOf(fallback++);
                    DepthDataDTO dto = new DepthDataDTO();
                    dto.setPrice(price);
                    dto.setAmount(size);
                    if (entryType == MDEntryType.BID) newBids.put(entryId, dto);
                    else                               newAsks.put(entryId, dto);
                }
            }

            // Full replacement of the book for this symbol
            MarketBookInfo.bidBookMap.put(symbol, newBids);
            MarketBookInfo.askBookMap.put(symbol, newAsks);
            // Also refresh syncTimeMap — spec: OZ may send W periodically even in incremental mode
            OnezeroReconnectCron.syncTimeMap.put(datasource, System.currentTimeMillis());
            if (!newBids.isEmpty() || !newAsks.isEmpty()) {
                log.info("OneZero [{}] full refresh: bids={}, asks={}", symbol, newBids.size(), newAsks.size());
            } else {
                log.debug("OneZero [{}] full refresh: empty book (reset)", symbol);
            }
            sendSymbolDepthForSymbol(symbol, sendingTime);

        } catch (Exception e) {
            log.error("OneZero full refresh error: {}; FIX: {}", e.getMessage(), message);
        }
    }

    /**
     * 增量刷新 MarketDataIncrementalRefresh (35=X)
     *
     * MDUpdateAction <279>:
     *   '0' = New    -- 新增报价条目
     *   '1' = Change -- 更新已有条目（相同 MDEntryID）
     *   '2' = Delete -- 删除条目（OZ 规范：MDEntryID 未知时应忽略）
     *
     * 重复组字段：
     *   <279> MDUpdateAction, <269> MDEntryType, <55> Symbol,
     *   <278> MDEntryID (String), <270> MDEntryPx, <271> MDEntrySize
     */
    public void onMessage(MarketDataIncrementalRefresh message, SessionID sessionID) {
        try {
            LocalDateTime sendingTime = null;
            if (message.getHeader().isSetField(52)) sendingTime = message.getHeader().getUtcTimeStamp(52);
            if (sendingTime == null) return;

            // Update heartbeat for reconnect monitor
            OnezeroReconnectCron.syncTimeMap.put(datasource, System.currentTimeMillis());

            Set<String> updatedSymbols = new HashSet<>();
            List<Group> groups = message.getGroups(268); // NoMDEntries

            for (Group group : groups) {
                try {
                    char updateAction = group.getChar(MDUpdateAction.FIELD); // MDUpdateAction
                    char entryType   = group.getChar(MDEntryType.FIELD);     // MDEntryType
                    String symbol    = group.getString(55);                   // Symbol
                    String entryId   = group.getString(278);                  // MDEntryID

                    // Only handle Bid(0) and Offer(1); ignore Trade(2)
                    if (entryType != MDEntryType.BID && entryType != MDEntryType.OFFER) continue;

                    ConcurrentHashMap<String, ConcurrentHashMap<String, DepthDataDTO>> bookMap =
                        (entryType == MDEntryType.BID) ? MarketBookInfo.bidBookMap : MarketBookInfo.askBookMap;

                    if (updateAction == MDUpdateAction.NEW || updateAction == MDUpdateAction.CHANGE) { // New or Change
                        BigDecimal price = group.isSetField(270) ? group.getDecimal(270) : null;
                        BigDecimal size  = group.isSetField(271) ? group.getDecimal(271) : BigDecimal.ZERO;
                        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
                            DepthDataDTO dto = new DepthDataDTO();
                            dto.setPrice(price);
                            dto.setAmount(size);
                            bookMap.computeIfAbsent(symbol, k -> new ConcurrentHashMap<>()).put(entryId, dto);
                            updatedSymbols.add(symbol);
                        }
                    } else if (updateAction == MDUpdateAction.DELETE) { // Delete
                        // Per spec: ignore Delete for unknown MDEntryID
                        ConcurrentHashMap<String, DepthDataDTO> book = bookMap.get(symbol);
                        if (book != null && book.containsKey(entryId)) {
                            book.remove(entryId);
                            updatedSymbols.add(symbol);
                        }
                    }
                } catch (Exception e) {
                    log.error("OneZero incremental entry error: {}", e.getMessage());
                }
            }

            final LocalDateTime ts = sendingTime;
            updatedSymbols.forEach(sym -> sendSymbolDepthForSymbol(sym, ts));

        } catch (Exception e) {
            log.error("OneZero incremental refresh error: {}; FIX: {}", e.getMessage(), message);
        }
    }

    /** Build sorted Bids/Asks and push to MQTT */
    private void sendSymbolDepthForSymbol(String symbol, LocalDateTime sendingTime) {
        ConcurrentHashMap<String, DepthDataDTO> bidBook = MarketBookInfo.bidBookMap.get(symbol);
        ConcurrentHashMap<String, DepthDataDTO> askBook = MarketBookInfo.askBookMap.get(symbol);
        if (bidBook == null || askBook == null) return;

        // Bids: high to low
        List<DepthDataDTO> sortedBids = bidBook.values().stream()
            .filter(d -> d != null && d.getPrice().compareTo(BigDecimal.ZERO) > 0)
            .sorted(Comparator.comparing(DepthDataDTO::getPrice).reversed())
            .collect(Collectors.toList());

        // Asks: low to high
        List<DepthDataDTO> sortedAsks = askBook.values().stream()
            .filter(d -> d != null && d.getPrice().compareTo(BigDecimal.ZERO) > 0)
            .sorted(Comparator.comparing(DepthDataDTO::getPrice))
            .collect(Collectors.toList());

        if (!sortedBids.isEmpty() && !sortedAsks.isEmpty()) {
            sendSymbolDepth(datasource, symbol, sendingTime, sortedBids, sortedAsks);
            MarketBookInfo.marketMapOld.put(symbol + "-0", JSON.toJSONString(sortedBids));
            MarketBookInfo.marketMapOld.put(symbol + "-1", JSON.toJSONString(sortedAsks));
        }
    }

    /**
     * Subscribe to market data (full refresh / MDUpdateType=0, one request per symbol)
     *
     * OZ spec requires NoMDEntryTypes <267> = 2 (both Bid and Offer must be declared)
     */
    public void subscribe(String... symbols) {
        doSubscribe(symbols, '1');
    }

    /** Unsubscribe */
    public void unsubscribe(String... symbols) {
        doSubscribe(symbols, '2');
    }

    private void doSubscribe(String[] symbols, char subType) {
        for (String symbol : symbols) {
            // Skip denied symbols when subscribing (not when unsubscribing)
            if (subType == '1' && denied.contains(symbol)) {
                log.debug("OneZero [{}] skipping denied symbol: {}", datasource, symbol);
                continue;
            }
            try {
                MarketDataRequest req = new MarketDataRequest(
                    new MDReqID(symbol + "-" + id++),  // per-symbol unique MDReqID
                    new SubscriptionRequestType(subType),
                    new MarketDepth(0)
                );
                req.set(new MDUpdateType(MDUpdateType.FULL_REFRESH));

                // NoMDEntryTypes = 2 (spec required: both Bid and Offer)
                Group bidType = new Group(NoMDEntryTypes.FIELD, MDEntryType.FIELD);
                bidType.setField(new MDEntryType(MDEntryType.BID));
                req.addGroup(bidType);

                Group askType = new Group(NoMDEntryTypes.FIELD, MDEntryType.FIELD);
                askType.setField(new MDEntryType(MDEntryType.OFFER));
                req.addGroup(askType);

                // Symbol
                Group symGroup = new Group(NoRelatedSym.FIELD, Symbol.FIELD);
                symGroup.setField(new Symbol(symbol));
                req.addGroup(symGroup);

                Session.sendToTarget(req, sender, target);
            } catch (Exception e) {
                log.error("OneZero subscribe {} error: {}", symbol, e.getMessage());
            }
        }
    }

    /*** MQTT push ***/

    private IMarketService marketService;
    private synchronized IMarketService getMarketService() {
        if (marketService == null) marketService = SpringUtil.getBean(IMarketService.class);
        return marketService;
    }

    /**
     * Push depth data to MQTT
     * Topic format: {datasource}-{symbol} (e.g. "oz1-EURUSD")
     */
    private void sendSymbolDepth(String datasource, String symbol, LocalDateTime sendingTime,
                                 List<DepthDataDTO> bidList, List<DepthDataDTO> askList) {
        if (StaticCacheInfo.dsOnOffMap.containsKey(datasource) && StaticCacheInfo.dsOnOffMap.get(datasource)) {
            try {
                Instant instant = sendingTime.toInstant(ZoneOffset.UTC);
                long timestamp = instant.toEpochMilli();
                getMarketService().sendPriceBook(
                    new SymbolDepthDTO(timestamp, datasource + "-" + symbol, null, null, askList, bidList)
                );
            } catch (Exception e) {
                log.error("OneZero {} send depth error: {}", datasource + "-" + symbol, e.getMessage());
            }
        }
    }

    // ============================= A-Book 飞单支持 =============================

    /**
     * A-Book: 向 OneZero 发送 NewOrderSingle (35=D)
     * OrdType=1 (Market), TimeInForce=3 (IOC)
     *
     * OZ 规范：Market+IOC 无需 QuoteID 和 Price；
     * Previously Quoted (OrdType=D) 需要 QuoteID<117>（我方无法提供），故改用 Market。
     *
     * @param vo 对冲订单 VO（含 orderId、symbol、buySell、qty）
     * @return clOrdId 客户订单 ID（用于追踪回报）
     */
    public String sendOrder(HedgeOrderVO vo) {
        if (sessionId == null) {
            log.error("OneZero [{}] sendOrder failed — not connected", datasource);
            return null;
        }
        String clOrdId = datasource + "-" + clOrdSeq.incrementAndGet();
        boolean isLimit = vo.getPrice() != null && vo.getPrice().compareTo(BigDecimal.ZERO) > 0;
        try {
            NewOrderSingle order = new NewOrderSingle(
                new ClOrdID(clOrdId),
                new Side("BUY".equalsIgnoreCase(vo.getBuySell()) ? Side.BUY : Side.SELL),
                new TransactTime(),
                new OrdType(isLimit ? OrdType.LIMIT : OrdType.MARKET)
            );
            order.set(new Symbol(vo.getSymbol()));
            order.set(new OrderQty(vo.getQty().doubleValue()));
            if (isLimit) {
                order.set(new Price(vo.getPrice().doubleValue()));
                order.set(new TimeInForce(TimeInForce.GOOD_TILL_CANCEL));
            } else {
                order.set(new TimeInForce(TimeInForce.IMMEDIATE_OR_CANCEL));
            }

            clOrdToOrderId.put(clOrdId, vo.getOrderId());
            clOrdToVO.put(clOrdId, vo);
            orderIdToClOrdId.put(vo.getOrderId(), clOrdId);
            Session.sendToTarget(order, sender, target);
            log.info("OneZero [{}] NewOrderSingle sent: clOrdId={} symbol={} side={} qty={} ordType={} price={}",
                datasource, clOrdId, vo.getSymbol(), vo.getBuySell(), vo.getQty(),
                isLimit ? "LIMIT" : "MARKET", isLimit ? vo.getPrice() : null);
        } catch (Exception e) {
            clOrdToOrderId.remove(clOrdId);
            clOrdToVO.remove(clOrdId);
            orderIdToClOrdId.remove(vo.getOrderId());
            log.error("OneZero [{}] sendOrder error: {}", datasource, e.getMessage(), e);
            return null;
        }
        return clOrdId;
    }

    /**
     * A-Book 撤单：发送 OrderCancelRequest (35=F) 到 OneZero LP
     *
     * @param orderId  trade-core 订单 ID（用于反查 clOrdId）
     * @param clOrdId  可选，若非 null 则直接使用；否则从 orderIdToClOrdId 反查
     */
    public boolean cancelOrder(Long orderId, String clOrdId) {
        if (sessionId == null) {
            log.error("OneZero [{}] cancelOrder failed — not connected", datasource);
            return false;
        }
        String resolvedClOrdId = clOrdId != null ? clOrdId : orderIdToClOrdId.get(orderId);
        if (resolvedClOrdId == null) {
            log.warn("OneZero [{}] cancelOrder: no active clOrdId for orderId={}", datasource, orderId);
            return false;
        }
        HedgeOrderVO origVO = clOrdToVO.get(resolvedClOrdId);
        try {
            OrderCancelRequest cancelReq = new OrderCancelRequest(
                new OrigClOrdID(resolvedClOrdId),
                new ClOrdID(datasource + "-X" + clOrdSeq.incrementAndGet()),
                new Side(origVO != null && "BUY".equalsIgnoreCase(origVO.getBuySell()) ? Side.BUY : Side.SELL),
                new TransactTime()
            );
            if (origVO != null) {
                cancelReq.set(new Symbol(origVO.getSymbol()));
            }
            Session.sendToTarget(cancelReq, sender, target);
            log.info("OneZero [{}] OrderCancelRequest sent: origClOrdId={} orderId={}", datasource, resolvedClOrdId, orderId);
            return true;
        } catch (Exception e) {
            log.error("OneZero [{}] cancelOrder error: {}", datasource, e.getMessage(), e);
            return false;
        }
    }

    /**
     * A-Book: 处理 ExecutionReport (35=8)
     * ExecType=F → 成交; ExecType=8 → 拒绝
     */
    public void onMessage(ExecutionReport message, SessionID sessionID) {
        try {
            String clOrdId   = message.isSetClOrdID()  ? message.getClOrdID().getValue()  : null;
            String lpOrderId = message.isSetOrderID()   ? message.getOrderID().getValue()  : null;
            char   execType  = message.isSetExecType()  ? message.getExecType().getValue() : '\0';
            char   ordStatus = message.isSetOrdStatus() ? message.getOrdStatus().getValue(): '\0';

            BigDecimal execPrice = message.isSetLastPx() ? BigDecimal.valueOf(message.getLastPx().getValue()) : null;
            String rejectReason  = message.isSetText()   ? message.getText().getValue()    : null;

            log.info("OneZero [{}] ExecutionReport: clOrdId={} lpOrderId={} execType={} ordStatus={} execPrice={}",
                datasource, clOrdId, lpOrderId, execType, ordStatus, execPrice);

            if (clOrdId == null) return;

            Long tradeOrderId = clOrdToOrderId.get(clOrdId);
            if (tradeOrderId == null) {
                // Not our order (market data heartbeat etc.)
                return;
            }

            int hedgeStatus;
            if (execType == ExecType.TRADE && ordStatus == OrdStatus.FILLED) { // ExecType=F (TRADE) + OrdStatus=2: full fill
                hedgeStatus = 2;
                clOrdToOrderId.remove(clOrdId);
                clOrdToVO.remove(clOrdId);
                orderIdToClOrdId.remove(tradeOrderId);
            } else if (execType == ExecType.REJECTED) {    // ExecType=8: rejected
                hedgeStatus = 3;
                clOrdToOrderId.remove(clOrdId);
                clOrdToVO.remove(clOrdId);
                orderIdToClOrdId.remove(tradeOrderId);
            } else if (execType == ExecType.TRADE && ordStatus == OrdStatus.PARTIALLY_FILLED) { // ExecType=F (TRADE) + OrdStatus=1: partial fill
                hedgeStatus = 4;
                // 计算剩余量并重新发单
                try {
                    BigDecimal cumQty = message.isSetField(CumQty.FIELD)
                        ? BigDecimal.valueOf(message.getField(new CumQty()).getValue()) : BigDecimal.ZERO;
                    HedgeOrderVO origVO = clOrdToVO.get(clOrdId);
                    if (origVO != null) {
                        BigDecimal remaining = origVO.getQty().subtract(cumQty);
                        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                            HedgeOrderVO retryVO = new HedgeOrderVO();
                            retryVO.setDatasource(origVO.getDatasource());
                            retryVO.setOrderId(origVO.getOrderId());
                            retryVO.setSymbol(origVO.getSymbol());
                            retryVO.setBuySell(origVO.getBuySell());
                            retryVO.setQty(remaining);
                            retryVO.setPrice(origVO.getPrice());
                            // 移除旧 clOrdId 后重新发单
                            clOrdToOrderId.remove(clOrdId);
                            clOrdToVO.remove(clOrdId);
                            String newClOrdId = sendOrder(retryVO);
                            log.info("OneZero [{}] PartialFill resend: orderId={} cumQty={} remaining={} newClOrdId={}",
                                datasource, tradeOrderId, cumQty, remaining, newClOrdId);
                        }
                    }
                } catch (Exception pe) {
                    log.warn("OneZero [{}] PartialFill resend error: {}", datasource, pe.getMessage());
                }
            } else if (execType == ExecType.CANCELED) { // ExecType=4: canceled/timeout (IOC expired)
                hedgeStatus = 3;
                clOrdToOrderId.remove(clOrdId);
                clOrdToVO.remove(clOrdId);
                orderIdToClOrdId.remove(tradeOrderId);
            } else {
                // ExecType=A (PendingNew), ExecType=0 (New/Accepted), ExecType=I (OrderStatus) — informational
                log.debug("OneZero [{}] ExecutionReport informational: execType={} ordStatus={}", datasource, execType, ordStatus);
                return;
            }

            // Callback to trade-core via IHedgeResultListener bean (implemented in trade-market)
            try {
                ILpResultListener listener = SpringUtil.getBean(ILpResultListener.class);
                listener.onExecutionReport(tradeOrderId, lpOrderId, clOrdId,
                    execPrice, hedgeStatus, rejectReason, message.toString(), datasource);
            } catch (Exception e) {
                log.error("OneZero [{}] hedge callback error for orderId={}: {}", datasource, tradeOrderId, e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("OneZero ExecutionReport parse error: {}", e.getMessage(), e);
        }
    }

    /**
     * A-Book: 处理 OrderCancelReject (35=9) — LP 拒绝我方撤单
     * 撤单失败说明订单在 LP 侧仍处于活跃状态，需通知 trade-core (hedgeStatus=5)
     */
    public void onMessage(OrderCancelReject message, SessionID sessionID) {
        try {
            String clOrdId     = message.isSetClOrdID()     ? message.getClOrdID().getValue()     : "?";
            String origClOrdId = message.isSetOrigClOrdID() ? message.getOrigClOrdID().getValue() : "?";
            int    cxlRejReason = message.isSetCxlRejReason()  ? message.getCxlRejReason().getValue()  : -1;
            char   ordStatus    = message.isSetOrdStatus()     ? message.getOrdStatus().getValue()     : '\0';
            String text         = message.isSetText()           ? message.getText().getValue()           : "";
            // cxlRejReason: 0=too late, 1=unknown order, 3=pending cancel/replace, 99=other
            log.warn("OneZero [{}] OrderCancelReject: clOrdId={} origClOrdId={} cxlRejReason={} ordStatus={} text={}",
                datasource, clOrdId, origClOrdId, cxlRejReason, ordStatus, text);

            // Look up trade-core orderId via origClOrdId (the original order's ClOrdID)
            Long tradeOrderId = clOrdToOrderId.get(origClOrdId);
            if (tradeOrderId == null) {
                log.warn("OneZero [{}] OrderCancelReject: no active orderId for origClOrdId={}, skip callback", datasource, origClOrdId);
                return;
            }
            // Notify trade-core: cancel was rejected, order still live at LP (hedgeStatus=5)
            String rejectReason = "CancelReject cxlRejReason=" + cxlRejReason + (text.isEmpty() ? "" : " text=" + text);
            try {
                ILpResultListener listener = SpringUtil.getBean(ILpResultListener.class);
                listener.onExecutionReport(tradeOrderId, null, origClOrdId,
                    null, 5, rejectReason, message.toString(), datasource);
            } catch (Exception e) {
                log.error("OneZero [{}] OrderCancelReject callback error for orderId={}: {}", datasource, tradeOrderId, e.getMessage(), e);
            }
        } catch (Exception e) {
            log.error("OneZero OrderCancelReject parse error: {}", e.getMessage(), e);
        }
    }

    /**
     * 产品查询：发送 SecurityListRequest (35=x) 到 OneZero
     * SecurityListRequestType=4 表示查询全部可交易品种
     */
    public void requestSecurityList() {
        if (sessionId == null) {
            log.warn("OneZero [{}] requestSecurityList: not connected", datasource);
            return;
        }
        try {
            SecurityListRequest req = new SecurityListRequest(
                new SecurityReqID(datasource + "-seclist"),
                new SecurityListRequestType(SecurityListRequestType.ALL_SECURITIES)
            );
            Session.sendToTarget(req, sender, target);
            log.info("OneZero [{}] SecurityListRequest sent", datasource);
        } catch (Exception e) {
            log.error("OneZero [{}] requestSecurityList error: {}", datasource, e.getMessage(), e);
        }
    }

    /**
     * 产品查询响应：处理 SecurityList (35=y)
     * 解析可交易品种列表并缓存到 StaticCacheInfo.dsSymbolListMap
     */
    public void onMessage(SecurityList message, SessionID sessionID) {
        try {
            int result = message.isSetSecurityRequestResult()
                ? message.getSecurityRequestResult().getValue() : -1;
            if (result != 0) {
                log.warn("OneZero [{}] SecurityList result={} (non-zero = error)", datasource, result);
                return;
            }
            List<String> symbols = new java.util.ArrayList<>();
            if (message.isSetNoRelatedSym()) {
                List<Group> groups = message.getGroups(NoRelatedSym.FIELD);
                for (Group g : groups) {
                    if (g.isSetField(Symbol.FIELD)) {
                        symbols.add(g.getString(Symbol.FIELD));
                    }
                }
            }
            StaticCacheInfo.dsSymbolListMap.put(datasource, symbols);
            log.info("OneZero [{}] SecurityList received: {} symbols", datasource, symbols.size());
            if (log.isDebugEnabled()) {
                log.debug("OneZero [{}] symbols: {}", datasource, symbols);
            }
        } catch (Exception e) {
            log.error("OneZero SecurityList parse error: {}", e.getMessage(), e);
        }
    }
}
