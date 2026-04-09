package org.trade.market.onezero.market;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.onezero.cron.OnezeroReconnectCron;
import org.trade.market.service.IMarketService;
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
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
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
        } else if (type.equals(Logon.MSGTYPE)) {
            onMessage((Logon) message, sessionID);
        } else if (type.equals(Logout.MSGTYPE)) {
            onMessage((Logout) message, sessionID);
        } else {
            onMessage(message, sessionID);
        }
    }

    @Override
    public void onMessage(Message message, SessionID sessionID) {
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
            log.warn("OneZero [{}] MarketDataRequestReject (35=Y): MDReqID={} text={}",
                datasource, mdReqId, text);
            // Blacklist symbols with insufficient permissions (OZ reason=3)
            String lower = text.toLowerCase();
            if (lower.contains("insufficient") || lower.contains("not authorized") || lower.contains("permission")) {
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
     * Subscribe to market data (incremental refresh, one request per symbol)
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
}
