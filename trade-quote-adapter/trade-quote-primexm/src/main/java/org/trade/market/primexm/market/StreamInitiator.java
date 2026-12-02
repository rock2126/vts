package org.trade.market.primexm.market;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.util.StopWatch;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.primexm.cron.PrimexmReconnectCron;
import org.trade.market.service.ILpResultListener;
import org.trade.market.service.IMarketService;
import org.trade.market.vo.HedgeOrderVO;
import org.trade.market.vo.HedgeExecution;
import org.trade.market.vo.HedgeLegId;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
import quickfix.Message;
import quickfix.MessageCracker;
import quickfix.*;
import quickfix.field.*;
import quickfix.fix44.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
public class StreamInitiator extends MessageCracker implements Application {

	// 报价日志
//	private static Logger priceLog = LoggerFactory.getLogger("priceLog");

	private final String quoteSourceCode;
    private final String fixUsername;
    private final String fixPassword;
    private final String sender;
    private final String target;
    private SessionID sessionId = null;
    private int id = 1;

    /** A-Book: ClOrdID sequence counter */
    private final AtomicLong clOrdSeq = new AtomicLong(System.currentTimeMillis());
    /** A-Book: map clOrdId → trade-core orderId (for ExecutionReport callback) */
    public final ConcurrentHashMap<String, Long> clOrdToOrderId = new ConcurrentHashMap<>();
    /** A-Book: map clOrdId → original HedgeOrderVO (for cancellation) */
    public final ConcurrentHashMap<String, HedgeOrderVO> clOrdToVO = new ConcurrentHashMap<>();
    /** A-Book: active FIX legs grouped by trade-core order ID. */
    private final ConcurrentHashMap<Long, ActiveClOrdIds> activeClOrdIdsByOrderId = new ConcurrentHashMap<>();

    private static final class ActiveClOrdIds {
        private final Set<String> values = new HashSet<>();
    }

    public StreamInitiator(String quoteSourceCode, String fixUsername, String fixPassword, String sender, String target) {
        super();
        this.quoteSourceCode = quoteSourceCode;
        this.fixUsername = fixUsername;
        this.fixPassword = fixPassword;
        this.sender = sender;
        this.target = target;
    }

    @Override
    public void onCreate(final SessionID sessionID) {
        log.info("Session created: " + sessionID);
    }

	@Override
    public void onLogon(final SessionID sessionID) {
		log.info("Login: {}", sessionID);
        sessionId = sessionID;
		// 登录后自动查询 LP 可交易品种列表
		requestSecurityList();
    }

    @Override
    public void onLogout(final SessionID sessionID) {
		log.info("Logout: {}", sessionID);
    }

    @Override
    public void toAdmin(final Message message, final SessionID sessionID) {
        try {
            if (message.getHeader().getField(new MsgType()).getValue().equals(MsgType.LOGON)) {
                message.setField(new Username(fixUsername));
                message.setField(new Password(fixPassword));
                message.setField(new ResetSeqNumFlag(true));
				log.info("Attempting Login: {}", message);
            }
        } catch (Exception e) {
			log.error("异常 Exception: ", e);
            e.printStackTrace();
        }
    }

    @Override
    public void fromAdmin(final Message message, final SessionID sessionID) {
		log.info("FromAdmin: {}", message);
		log.info("Session: {}", sessionID);
    }

    @Override
    public void toApp(final Message message, final SessionID sessionID) {
//		log.info("toApp Stream Request: {}", message);
    }

    @Override
    public void fromApp(final Message message, final SessionID sessionID) {
//        log.info("fromApp Stream Response: " + message);

        try {
            crack(message, sessionID);
        } catch (Exception e) {
			log.error("异常 Exception: ", e);
            e.printStackTrace();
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
        if (type.equals(MassQuote.MSGTYPE)) {
			onMessage((MassQuote) message, sessionID);
        } else if (type.equals(MarketDataSnapshotFullRefresh.MSGTYPE)) {
			onMessage((MarketDataSnapshotFullRefresh) message, sessionID);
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

	@Override
    public void onMessage(Message message, SessionID sessionID) {
    }

    //Cracker
    public void onMessage(Logon message, SessionID sessionID) {
		log.info("Logon Stream Response: " + message);
	}

    public void onMessage(Logout message, SessionID sessionID) {
		log.info("Logout Stream Response: " + message);
	}

	/**
	 * 增量更新行情
	 * @param message
	 * @param sessionID
	 * @throws FieldNotFound
	 * @throws SessionNotFound
	 * @throws InterruptedException
	 *
	 * 【52】 SendingTime 传输时间
	 * 【296】 NoQuoteSets 以下报价集数量
	 * 【302】 QuoteSetID MDReqID（标签262） MarketDataRequest）。使用此值来标识此特定数据所对应的符号QuoteSet指的是。
	 * 【295】 NoQuoteEntries 报价条目数
	 * 【299】 QuoteEntryID 唯一市场数据标识符（0<=x<深度）。当前的QuoteSet数据将替换之前的数据 在相同条件下收到的QuoteSet数据 QuoteEntryID
	 *                      TODO 注：标签299只是表示单个流，用于替换该流中的最新信息。它不表示价格的位置书中的更新。
	 * 【134】 BidSize 最大出价大小。未设置=无更改。-1=取消报价
	 * 【135】 OfferSize 最大报价金额。未设置=无更改。-1=取消报价
	 * 【188】 BidSpotRate 即期出价率。未设置=无更改
	 * 【190】 OfferSpotRate 即期要价。未设置=无更改
	 *
	 * 【117】 QuoteID 如果设置了QuoteID，客户端必须响应立即与a MassQuote致谢反映了这一点标签117中的值
	 * 【106】 QuoteSetID 安全发行人的名称/ID TODO 注意：此标签通常不会发送仅在定价/流媒体时填充连接器流设置上的模式已设置聚合。
	 */
    public void onMessage(MassQuote message, SessionID sessionID) {
//		priceLog.info("增量【FIX】: {}", message);
		try {
			StopWatch stopWatch = new StopWatch();
			stopWatch.start();

			if (message.isSetField(QuoteID.FIELD)) {
				replyBack(message.getString(QuoteID.FIELD));
			}
			LocalDateTime sendingTime = null;
			if (message.getHeader().isSetField(52)) sendingTime = message.getHeader().getUtcTimeStamp(52);
			if (message.isSetField(296) && sendingTime != null && !MarketBookInfo.marketMap.isEmpty()) {
				PrimexmReconnectCron.syncTimeMap.put(quoteSourceCode, System.currentTimeMillis());

				List<Group> groups1 = message.getGroups(296);
				for (Group group1 : groups1) {
					try {
						String quoteSetID302 = group1.getString(302);
						// 订单薄是否初始化
						if (MarketBookInfo.marketMap.containsKey(quoteSetID302 + "-0") && MarketBookInfo.marketMap.containsKey(quoteSetID302 + "-1")) {
							if (group1.isSetField(295)) {
//								priceLog.info( "增量前【MarketBook】{}： Bids: {}; Asks: {}", quoteSetID302, JSON.toJSONString(jsonBidsOld), JSON.toJSONString(jsonAsksOld));
								List<Group> groups2 = group1.getGroups(295);
								for (Group group2 : groups2) {
									Integer quoteEntryID299 = group2.getInt(299);
									// 更新bid
									BigDecimal bidSize134 = null;
									if (group2.isSetField(134)) bidSize134 = group2.getDecimal(134);
									BigDecimal bidSpotRate188 = null;
									if (group2.isSetField(188)) bidSpotRate188 = group2.getDecimal(188);
									if (bidSize134 != null || (bidSpotRate188 != null && bidSpotRate188.compareTo(BigDecimal.ZERO) > 0)) {
										if (bidSize134 != null && bidSize134.compareTo(new BigDecimal(-1)) == 0)
											MarketBookInfo.removeMarketBook(quoteSetID302 + "-0", quoteEntryID299);
										else MarketBookInfo.updateMarketBook(quoteSetID302 + "-0", quoteEntryID299, bidSpotRate188, bidSize134);
									}
									// 更新ask
									BigDecimal offerSize135 = null;
									if (group2.isSetField(135)) offerSize135 = group2.getDecimal(135);
									BigDecimal offerSpotRate190 = null;
									if (group2.isSetField(190)) offerSpotRate190 = group2.getDecimal(190);
									if (offerSize135 != null || (offerSpotRate190 != null && offerSpotRate190.compareTo(BigDecimal.ZERO) > 0)) {
										if (offerSize135 != null && offerSize135.compareTo(new BigDecimal(-1)) == 0)
											MarketBookInfo.removeMarketBook(quoteSetID302 + "-1", quoteEntryID299);
										else MarketBookInfo.updateMarketBook(quoteSetID302 + "-1", quoteEntryID299, offerSpotRate190, offerSize135);
									}
								}
//								priceLog.info( "增量后【MarketBook】{}： Bids: {}; Asks: {}", quoteSetID302, JSON.toJSONString(MarketBookInfo.marketMap.get(quoteSetID302 + "-0")), JSON.toJSONString(MarketBookInfo.marketMap.get(quoteSetID302 + "-1")));
							}
							// 新价格数据
							List<DepthDataDTO> jsonBidsNew = MarketBookInfo.marketMap.get(quoteSetID302 + "-0");
							List<DepthDataDTO> jsonAsksNew = MarketBookInfo.marketMap.get(quoteSetID302 + "-1");
							if (jsonBidsNew != null && jsonAsksNew != null && jsonBidsNew.size() > 0 && jsonAsksNew.size() > 0) {
								// Bids 排序价格 高 > 低
								List<DepthDataDTO> jsonBidsNewSort = jsonBidsNew.stream()
									.filter(obj -> obj != null && obj.getPrice().compareTo(BigDecimal.ZERO) != 0) 	// 过滤掉价格为0的项
									.sorted(Comparator.comparing(obj -> obj.getPrice(), Comparator.reverseOrder())) 	// 按价格排序 高 > 低
									.collect(Collectors.toList());	// 收集结果为列表，然后转换为JSONArray
								// Asks 排序价格 低 > 高
								List<DepthDataDTO> jsonAsksNewSort = jsonAsksNew.stream()
									.filter(obj -> obj != null && obj.getPrice().compareTo(BigDecimal.ZERO) != 0) 	// 过滤掉价格为0的项
									.sorted(Comparator.comparing(obj -> obj.getPrice())) 	// 按价格排序 低 > 高
									.collect(Collectors.toList());	// 收集结果为列表，然后转换为JSONArray

								if (!jsonBidsNewSort.isEmpty() && !jsonAsksNewSort.isEmpty()) {
									// 推送订单薄
									sendSymbolDepth(quoteSourceCode, quoteSetID302, sendingTime, jsonBidsNewSort, jsonAsksNewSort);
									// 保存最新的订单薄
									MarketBookInfo.marketMapOld.put(quoteSetID302 + "-0", JSON.toJSONString(jsonBidsNewSort));
									MarketBookInfo.marketMapOld.put(quoteSetID302 + "-1", JSON.toJSONString(jsonAsksNewSort));
								}
							}
						}
					} catch (Exception e) {
						log.error("增量行情数据解析错误: {}; \n FIX: {}", e, message);
						e.printStackTrace();
					}
				}
			}
			stopWatch.stop();
			long totalTimeMillis = stopWatch.getTotalTimeMillis();
			if (totalTimeMillis > 100) log.info("增量数据更新耗时超100ms：{} ms; FIX: {}", totalTimeMillis, message);

			// 获取当前分钟的起始时间（时间戳）
//			long timestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).toEpochSecond(ZoneOffset.of("+08:00"));
//			priceLog.info( "增量【MarketBook】{}： {}", timestamp, JSON.toJSONString(MarketBookInfo.marketMap));
		} catch (Exception e) {
			log.error("增量行情数据错误: {}, \n FIX:{}", e, message);
			e.printStackTrace();
		}
	}

	/**
	 * 全量行情数据
	 * @param message
	 * @param sessionID
	 * @throws FieldNotFound
	 * @throws SessionNotFound
	 * @throws InterruptedException
	 *
	 * 【52】 SendingTime 传输时间
	 * 【55】 Symbol 品种名称
	 * 【262】 MDReqID 市场数据请求的ID
	 * 【268】 NoMDEntries 指定市场数据中的条目数消息。NoMDEntries的值为0表示没有条目，也就是说，这本书是空的。
	 * 【269】 MDEntryType 市场数据输入类型 0 = Bid 1 = Ask
	 * 【270】 MDEntryPx 市场数据输入价格
	 * 【271】 MDEntrySize 市场数据输入的数量
	 * 【299】 QuoteEntryID 如果是MarketDataRequest，则为必填项。MDUpdateType=增量刷新。唯一市场数据标识符（0<=x<深度）。
	 *                      TODO 注：标签299只是表示个人的密钥流，用于替换最新的该流中的信息。它并不表示价格更新在书中的位置。
	 */
    public void onMessage(MarketDataSnapshotFullRefresh message, SessionID sessionID) {
//		priceLog.info("全量【FIX】: {}", message);
		try {
			LocalDateTime sendingTime = null;
			String symbol = null;
			String MDReqID = null;

			if (message.getHeader().isSetField(52)) sendingTime = message.getHeader().getUtcTimeStamp(52);
			if (message.isSetSymbol()) symbol = message.getSymbol().getValue();
			if (message.isSetMDReqID()) MDReqID = message.getMDReqID().getValue();

			// 初始化订单薄
			if (symbol != null && MDReqID != null) MarketBookInfo.symbolMap.put(MDReqID, symbol);
			if (message.isSetNoMDEntries() && sendingTime != null) {
				List<Group> groups = message.getGroups(268);
				if (groups.size() > 0) {
					DepthDataDTO[] bidsNew = new DepthDataDTO[groups.size()];
					DepthDataDTO[] asksNew = new DepthDataDTO[groups.size()];
					for (Group group : groups) {
						// 组装报价JSON
						BigDecimal price270 = group.getDecimal(270);
						BigDecimal amount271 = group.getDecimal(271);
						DepthDataDTO depthInfo = new DepthDataDTO();
						depthInfo.setPrice(price270);
						depthInfo.setAmount(amount271);
						// 获取参数
						int mdEntryType = group.getInt(269);
						int quoteEntryID = group.getInt(299);
						// 存入Bids/Asks数组
						if (mdEntryType == 0) bidsNew[quoteEntryID] = depthInfo;
						else if (mdEntryType == 1) asksNew[quoteEntryID] = depthInfo;
					}

					// 初始化订单薄
					List<DepthDataDTO> bidsNewList = Arrays.asList(bidsNew);
					List<DepthDataDTO> asksNewList = Arrays.asList(asksNew);
					MarketBookInfo.initMarketBook(MDReqID, bidsNewList, asksNewList);
//					log.info("【{}】全量订单薄：MDReqID: {}, Bids: {}, Asks: {}", symbol, MDReqID, bidsNew, asksNew);

					// Bids 排序价格 高 > 低
					List<DepthDataDTO> jsonBidsNewSort = bidsNewList.stream()
						.filter(obj -> obj != null && obj.getPrice().compareTo(BigDecimal.ZERO) != 0) 	// 过滤掉价格为0的项
						.sorted(Comparator.comparing(obj -> obj.getPrice(), Comparator.reverseOrder())) 	// 按价格排序 高 > 低
						.collect(Collectors.toList());	// 收集结果为列表，然后转换为JSONArray
					// Asks 排序价格 低 > 高
					List<DepthDataDTO> jsonAsksNewSort = asksNewList.stream()
						.filter(obj -> obj != null && obj.getPrice().compareTo(BigDecimal.ZERO) != 0) 	// 过滤掉价格为0的项
						.sorted(Comparator.comparing(obj -> obj.getPrice())) 	// 按价格排序 低 > 高
						.collect(Collectors.toList());	// 收集结果为列表，然后转换为JSONArray
					log.info("【{}】全量订单薄排序：MDReqID: {}, Bids: {}, Asks: {}", symbol, MDReqID, jsonBidsNewSort, jsonAsksNewSort);

					if (!jsonBidsNewSort.isEmpty() && !jsonAsksNewSort.isEmpty()) {
						// 推送深度
						sendSymbolDepth(quoteSourceCode, MDReqID, sendingTime, jsonBidsNewSort, jsonAsksNewSort);
						// 保存最新的订单薄
						MarketBookInfo.marketMapOld.put(MDReqID + "-0", JSON.toJSONString(jsonBidsNewSort));
						MarketBookInfo.marketMapOld.put(MDReqID + "-1", JSON.toJSONString(jsonAsksNewSort));
					}
				}
			}
//			priceLog.info("全量【MarketBook】: {}", JSON.toJSONString(MarketBookInfo.marketMap));
		} catch (Exception e) {
			log.error("全量行情数据错误: {}; \n FIX: {}", e, message);
			e.printStackTrace();
		}
	}

	/** 订阅 */
	public void subscribe(String... symbols) {
		char subType = '1';
		subscribe(symbols, subType);
	}

	/** 取消订阅 */
    public void unsubscribe(String... symbols) {
		char subType = '2';
		subscribe(symbols, subType);
	}

	/** 订阅 */
	private void subscribe(String[] symbols, char subType) {
		for (String symbol : symbols) {
			try {
				MarketDataRequest message = new MarketDataRequest(new MDReqID(String.valueOf(id++)), new SubscriptionRequestType(subType), new MarketDepth(0));
				message.set(new MDUpdateType(MDUpdateType.INCREMENTAL_REFRESH));
				Group group = new Group(NoRelatedSym.FIELD, Symbol.FIELD);
				group.setField(new Symbol(symbol));
				message.addGroup(group);
				Session.sendToTarget(message, sender, target);
			} catch (Exception e) {
				log.error("订阅 {} 错误: {}", symbol, e);
				e.printStackTrace();
			}
		}
	}


    public void replyBack(String reply) throws SessionNotFound {
        MassQuoteAcknowledgement message = new MassQuoteAcknowledgement();
        message.setString(117, reply);
        Session.sendToTarget(message, sender, target);
    }

	/************************************************************ MQTT推送行情 ************************************************************/

	private IMarketService marketService;
	private synchronized IMarketService getMarketService() {
		if (marketService == null)  marketService = SpringUtil.getBean(IMarketService.class);
		return marketService;
	}

	/**
	 * A-Book 飞单：发送 NewOrderSingle (35=D) 到 PrimexM LP
	 *
	 * @param vo 对冲订单 VO（含 orderId、symbol、buySell、qty、price、quoteSourceCode）
	 * @return clOrdId 客户订单 ID（用于追踪回报）
	 */
	public String sendOrder(HedgeOrderVO vo) {
		if (sessionId == null) {
			log.error("PrimexM [{}] sendOrder failed — not connected", quoteSourceCode);
			return null;
		}
		String clOrdId = vo.getLegId() == null ? quoteSourceCode + "-" + clOrdSeq.incrementAndGet() : HedgeLegId.encode(vo.getLegId());
		boolean registered = false;
		try {
			NewOrderSingle order = new NewOrderSingle(
				new ClOrdID(clOrdId),
				new Side("BUY".equalsIgnoreCase(vo.getBuySell()) ? Side.BUY : Side.SELL),
				new TransactTime(),
				new OrdType(OrdType.PREVIOUSLY_QUOTED)
			);
			order.set(new Symbol(vo.getSymbol()));
			order.set(new OrderQty(vo.getQty().doubleValue()));
			order.set(new Price(vo.getPrice().doubleValue()));
			order.set(new TimeInForce(TimeInForce.IMMEDIATE_OR_CANCEL));
			order.setField(new BidPx(vo.getPrice().doubleValue()));
			order.setField(new OfferPx(vo.getPrice().doubleValue()));

			registerActiveOrder(clOrdId, vo);
			registered = true;
			if (!Session.sendToTarget(order, sessionId)) throw new IllegalStateException("FIX send failed");
			log.info("PrimexM [{}] NewOrderSingle sent: clOrdId={} symbol={} side={} qty={} price={}",
				quoteSourceCode, clOrdId, vo.getSymbol(), vo.getBuySell(), vo.getQty(), vo.getPrice());
		} catch (Exception e) {
			if (registered) removeActiveOrder(clOrdId, vo.getOrderId(), vo);
			log.error("PrimexM [{}] sendOrder error: {}", quoteSourceCode, e.getMessage(), e);
			return null;
		}
		return clOrdId;
	}

	/**
	 * A-Book 撤单：发送 OrderCancelRequest (35=F) 到 PrimexM LP
	 *
	 * @param orderId  trade-core 订单 ID（用于反查 clOrdId）
	 * @param clOrdId  可选；未提供时仅允许该 orderId 恰好对应一个活跃 FIX leg
	 */
	public boolean cancelOrder(Long orderId, String clOrdId) {
		if (sessionId == null) {
			log.error("PrimexM [{}] cancelOrder failed — not connected", quoteSourceCode);
			return false;
		}
		String resolvedClOrdId = resolveCancelClOrdId(orderId, clOrdId);
		if (resolvedClOrdId == null) {
			log.warn("PrimexM [{}] cancelOrder: no unambiguous active clOrdId for orderId={} clOrdId={}",
				quoteSourceCode, orderId, clOrdId);
			return false;
		}
		HedgeOrderVO origVO = clOrdToVO.get(resolvedClOrdId);
		if (origVO == null || !Objects.equals(origVO.getOrderId(), orderId)) return false;
		try {
			OrderCancelRequest cancelReq = new OrderCancelRequest(
				new OrigClOrdID(resolvedClOrdId),
				new ClOrdID(quoteSourceCode + "-X" + clOrdSeq.incrementAndGet()),
				new Side("BUY".equalsIgnoreCase(origVO.getBuySell()) ? Side.BUY : Side.SELL),
				new TransactTime()
			);
			if (origVO != null) {
				cancelReq.set(new Symbol(origVO.getSymbol()));
			}
			if (!Session.sendToTarget(cancelReq, sessionId)) return false;
			log.info("PrimexM [{}] OrderCancelRequest sent: origClOrdId={} orderId={}", quoteSourceCode, resolvedClOrdId, orderId);
			return true;
		} catch (Exception e) {
			log.error("PrimexM [{}] cancelOrder error: {}", quoteSourceCode, e.getMessage(), e);
			return false;
		}
	}

	private void registerActiveOrder(String clOrdId, HedgeOrderVO vo) {
		if (vo.getOrderId() == null) throw new IllegalArgumentException("Missing trade-core order ID");
		Long existingOrderId = clOrdToOrderId.putIfAbsent(clOrdId, vo.getOrderId());
		if (existingOrderId != null) throw new IllegalStateException("ClOrdID already active: " + clOrdId);
		if (clOrdToVO.putIfAbsent(clOrdId, vo) != null) {
			clOrdToOrderId.remove(clOrdId, vo.getOrderId());
			throw new IllegalStateException("ClOrdID already active: " + clOrdId);
		}

		while (true) {
			ActiveClOrdIds active = activeClOrdIdsByOrderId.computeIfAbsent(vo.getOrderId(), ignored -> new ActiveClOrdIds());
			synchronized (active) {
				if (activeClOrdIdsByOrderId.get(vo.getOrderId()) != active) continue;
				active.values.add(clOrdId);
				return;
			}
		}
	}

	private void removeActiveOrder(String clOrdId, Long orderId, HedgeOrderVO vo) {
		clOrdToOrderId.remove(clOrdId, orderId);
		clOrdToVO.remove(clOrdId, vo);
		removeActiveClOrdId(orderId, clOrdId);
	}

	private String resolveCancelClOrdId(Long orderId, String requestedClOrdId) {
		if (orderId == null) return null;
		if (requestedClOrdId != null && !requestedClOrdId.isBlank()) {
			ActiveClOrdIds active = activeClOrdIdsByOrderId.get(orderId);
			if (active == null) return null;
			synchronized (active) {
				if (activeClOrdIdsByOrderId.get(orderId) != active || !active.values.contains(requestedClOrdId)) return null;
			}
			return Objects.equals(clOrdToOrderId.get(requestedClOrdId), orderId) ? requestedClOrdId : null;
		}

		while (true) {
			ActiveClOrdIds active = activeClOrdIdsByOrderId.get(orderId);
			if (active == null) return null;
			synchronized (active) {
				if (activeClOrdIdsByOrderId.get(orderId) != active) continue;
				if (active.values.size() != 1) return null;
				return active.values.iterator().next();
			}
		}
	}

	/**
	 * A-Book: 处理 ExecutionReport (35=8) — 成交/拒绝回报
	 */
	public void onMessage(ExecutionReport message, SessionID sessionID) {
		try {
			String clOrdId   = message.isSetClOrdID()  ? message.getClOrdID().getValue()  : null;
			String lpOrderId = message.isSetOrderID()   ? message.getOrderID().getValue()  : null;
			char   execType  = message.isSetExecType()  ? message.getExecType().getValue() : '\0';
			char ordStatus = message.isSetOrdStatus() ? message.getOrdStatus().getValue() : '\0';
			BigDecimal execPrice = message.isSetLastPx() ? BigDecimal.valueOf(message.getLastPx().getValue()) : null;
			String rejectReason  = message.isSetText()   ? message.getText().getValue()    : null;

			log.info("PrimexM [{}] ExecutionReport: clOrdId={} lpOrderId={} execType={} execPrice={}",
				quoteSourceCode, clOrdId, lpOrderId, execType, execPrice);

			if (clOrdId == null) return;
			if (message.isSetOrigClOrdID() && !clOrdToOrderId.containsKey(clOrdId)) {
				clOrdId = message.getOrigClOrdID().getValue();
			}
			Long tradeOrderId = clOrdToOrderId.get(clOrdId);
			if (tradeOrderId == null && HedgeLegId.decode(clOrdId) == null) return;

			HedgeExecution outcome = HedgeExecution.fromFix(execType, ordStatus,
			    message.isSetField(CumQty.FIELD) ? new BigDecimal(message.getString(CumQty.FIELD)) : null);
			if (outcome == null) return;
			try {
				ILpResultListener listener = SpringUtil.getBean(ILpResultListener.class);
				if (HedgeLegId.decode(clOrdId) != null) {
					listener.onLegReport(tradeOrderId, lpOrderId, clOrdId, execPrice, outcome.code, message.toString(), quoteSourceCode,
						message.isSetField(CumQty.FIELD) ? new BigDecimal(message.getString(CumQty.FIELD)) : null, false);
				} else {
					listener.onExecutionReport(tradeOrderId, lpOrderId, clOrdId,
						execPrice, outcome.code, rejectReason, message.toString(), quoteSourceCode);
				}
				if (outcome.terminal) {
					if (tradeOrderId != null) {
						clOrdToOrderId.remove(clOrdId, tradeOrderId);
						HedgeOrderVO currentVO = clOrdToVO.get(clOrdId);
						if (currentVO != null && Objects.equals(currentVO.getOrderId(), tradeOrderId)) {
							clOrdToVO.remove(clOrdId, currentVO);
						}
					} else {
						clOrdToOrderId.remove(clOrdId);
						clOrdToVO.remove(clOrdId);
					}
					if (tradeOrderId != null) removeActiveClOrdId(tradeOrderId, clOrdId);
				}
			} catch (Exception e) {
				log.error("PrimexM [{}] hedge callback error for orderId={}: {}", quoteSourceCode, tradeOrderId, e.getMessage(), e);
			}
		} catch (Exception e) {
			log.error("PrimexM ExecutionReport parse error: {}", e.getMessage(), e);
		}
	}

	private void removeActiveClOrdId(Long orderId, String clOrdId) {
		ActiveClOrdIds active = activeClOrdIdsByOrderId.get(orderId);
		if (active == null) return;
		synchronized (active) {
			active.values.remove(clOrdId);
			if (active.values.isEmpty()) activeClOrdIdsByOrderId.remove(orderId, active);
		}
	}

	/**
	 * A-Book: 处理 OrderCancelReject (35=9) — LP 拒绝我方撤单
	 */
	public void onMessage(OrderCancelReject message, SessionID sessionID) {
		try {
			String clOrdId     = message.isSetClOrdID()     ? message.getClOrdID().getValue()     : "?";
			String origClOrdId = message.isSetOrigClOrdID() ? message.getOrigClOrdID().getValue() : "?";
			String reason      = message.isSetText()         ? message.getText().getValue()         : "";
			log.warn("PrimexM [{}] OrderCancelReject: clOrdId={} origClOrdId={} reason={}",
				quoteSourceCode, clOrdId, origClOrdId, reason);
			Long orderId = clOrdToOrderId.get(origClOrdId);
			if (orderId != null) {
				SpringUtil.getBean(ILpResultListener.class).onExecutionReport(orderId, null, origClOrdId,
					null, 5, reason, message.toString(), quoteSourceCode);
			}
		} catch (Exception e) {
			log.error("PrimexM OrderCancelReject parse error: {}", e.getMessage(), e);
		}
	}

	/**
	 * 发送深度数据
         */
        private void sendSymbolDepth(String quoteSourceCode, String MDReqID, LocalDateTime sendingTime, List<DepthDataDTO> bidList, List<DepthDataDTO> askList) {
                // 验证行情源是否禁用、交易品种是否是报价时间和假期
                if (StaticCacheInfo.quoteSourceEnabledMap.containsKey(quoteSourceCode) && StaticCacheInfo.quoteSourceEnabledMap.get(quoteSourceCode)) {
                        try {
                                Instant sendingTimeInstant = sendingTime.toInstant(ZoneOffset.UTC);
                                long timestamp = sendingTimeInstant.toEpochMilli();
                                // 发送MQTT
                                getMarketService().sendPriceBook(new SymbolDepthDTO(timestamp, quoteSourceCode + "-" + MarketBookInfo.symbolMap.get(MDReqID), null, null, askList, bidList));
                        } catch (Exception e) {
                                log.error("{} 发送深度数据错误: {}",quoteSourceCode, e);
                                e.printStackTrace();
                        }
                }
        }

	/**
	 * 产品查询：发送 SecurityListRequest (35=x) 到 PrimexM
	 * SecurityListRequestType=4 表示查询全部可交易品种
	 */
	public void requestSecurityList() {
		if (sessionId == null) {
			log.warn("PrimexM [{}] requestSecurityList: not connected", quoteSourceCode);
			return;
		}
		try {
			SecurityListRequest req = new SecurityListRequest(
				new SecurityReqID(quoteSourceCode + "-seclist"),
				new SecurityListRequestType(SecurityListRequestType.ALL_SECURITIES)
			);
			Session.sendToTarget(req, sender, target);
			log.info("PrimexM [{}] SecurityListRequest sent", quoteSourceCode);
		} catch (Exception e) {
			log.error("PrimexM [{}] requestSecurityList error: {}", quoteSourceCode, e.getMessage(), e);
		}
	}

	/**
	 * 产品查询响应：处理 SecurityList (35=y)
	 * 解析可交易品种列表并缓存到 StaticCacheInfo.quoteSourceSymbolsMap
	 */
	public void onMessage(SecurityList message, SessionID sessionID) {
		try {
			int result = message.isSetSecurityRequestResult()
				? message.getSecurityRequestResult().getValue() : -1;
			if (result != 0) {
				log.warn("PrimexM [{}] SecurityList result={} (non-zero = error)", quoteSourceCode, result);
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
			StaticCacheInfo.quoteSourceSymbolsMap.put(quoteSourceCode, symbols);
			log.info("PrimexM [{}] SecurityList received: {} symbols", quoteSourceCode, symbols.size());
			if (log.isDebugEnabled()) {
				log.debug("PrimexM [{}] symbols: {}", quoteSourceCode, symbols);
			}
		} catch (Exception e) {
			log.error("PrimexM SecurityList parse error: {}", e.getMessage(), e);
		}
	}}