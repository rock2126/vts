package org.trade.listener.ws;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.WebSocketConnectionManager;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.trade.listener.job.SubscribeMarketCron;
import org.trade.listener.service.IOrderLimitListener;
import org.trade.listener.service.IOrderMarginListener;
import org.trade.listener.service.impl.OrderMarginListenerImpl;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class WebSocketService extends TextWebSocketHandler {

	@Autowired(required = false)
	private BladeRedis bladeRedis;
	@Autowired
	private WebSocketConfig webSocketConfig;
	@Autowired
	private IOrderLimitListener orderLimitListener;
	@Autowired
	private IOrderMarginListener orderMarginListener;

	private static final long QUOTE_STALE_MS = 60_000L;
	private static final long RESUBSCRIBE_COOLDOWN_MS = 60_000L;

	private WebSocketSession session;
	public static Long syncTime = 0L;
	public static ConcurrentHashMap<String, BigDecimal> historyBuyMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, BigDecimal> historySellMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, Long> topicLastQuoteTimeMap = new ConcurrentHashMap<>();
	private static final ConcurrentHashMap<String, Long> topicResubscribeTimeMap = new ConcurrentHashMap<>();

	/**
	 * 连接 websocket
	 */
	public void connect() {
		WebSocketConnectionManager manager = new WebSocketConnectionManager(new StandardWebSocketClient(), this, webSocketConfig.getUri());
		// 设置Token
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.set("Sec-WebSocket-Protocol", "WebSocket, " + webSocketConfig.getAccountToken());
		manager.setHeaders(httpHeaders);
		// 启动
		log.info("启动 websocket 连接");
		manager.start();
	}

	/**
	 * 断开连接 websocket
	 */
	public void disconnect() {
		if (session != null && session.isOpen()) {
			try {
				log.info("断开 websocket 连接");
				session.close();
			} catch (IOException e) {
				log.error("异常 IOException: {}", e.getMessage());
			}
		}
	}

	/**
	 * 发送订阅
	 * @param topic
	 * @param cancel
	 */
	public void sendSubscribe(String topic, Boolean cancel) {
		if (session != null && session.isOpen()) {
			try {
				JSONObject messageJson = new JSONObject();
				JSONObject headerJson = wsHeaderJson("subscribe");
				messageJson.put("header", headerJson);
				JSONObject bodyJson = new JSONObject();
				bodyJson.put("topic", topic);
				bodyJson.put("cancel", cancel);
				messageJson.put("body", bodyJson);

				log.info("发送订阅：{}", JSON.toJSONString(messageJson));
				session.sendMessage(new TextMessage(JSON.toJSONString(messageJson)));
				if (Boolean.TRUE.equals(cancel)) {
					topicLastQuoteTimeMap.remove(topic);
					topicResubscribeTimeMap.remove(topic);
				} else {
					long now = System.currentTimeMillis();
					topicLastQuoteTimeMap.putIfAbsent(topic, now);
					topicResubscribeTimeMap.put(topic, now);
				}
			} catch (IOException e) {
				log.error("异常 IOException: ", e);
			}
		} else {
			throw new IllegalStateException("WebSocket is not connected.");
		}
	}

	/**
	 * 发送心跳连接
	 */
	public void sendPing() {
		if (session != null && session.isOpen()) {
			try {
				JSONObject messageJson = new JSONObject();
				JSONObject headerJson = wsHeaderJson("heartbeat");
				messageJson.put("header", headerJson);
				JSONObject bodyJson = new JSONObject();
				messageJson.put("body", bodyJson);

				resubscribeStaleTopicsIfMarketActive(System.currentTimeMillis());
				log.info("行情更新时间：{}, 发送心跳连接!", DateUtil.format(new Date(WebSocketService.syncTime), "yyyy-MM-dd HH:mm:ss"));
				WebSocketMessage message = new TextMessage(JSON.toJSONString(messageJson));
				session.sendMessage(message);
			} catch (IOException e) {
				log.error("异常 IOException: ", e);
			}
		} else {
			throw new IllegalStateException("WebSocket is not connected.");
		}
	}

	/**
	 * 发送消息
	 * @param message
	 */
	public void sendMessage(String message) {
		if (session != null && session.isOpen()) {
			try {
				session.sendMessage(new TextMessage(message));
			} catch (IOException e) {
				log.error("异常 IOException: ", e);
			}
		} else {
			throw new IllegalStateException("WebSocket is not connected.");
		}
	}

	/**
	 * websocket 消息请求头
	 * @param msgId
	 * @return
	 */
	@NotNull
	private JSONObject wsHeaderJson(String msgId) {
		long time = new Date().getTime();
		JSONObject headerJson = new JSONObject();
		headerJson.put("tenantId", "000000");
		headerJson.put("userId", "123456789");
		headerJson.put("msgId", msgId);
		headerJson.put("flowId", time);
		return headerJson;
	}

	/**
	 * 判断 webSocket 是否连接
	 * @return
	 */
	public Boolean isConnected() {
		return session != null && this.session.isOpen();
	}

	/**
	 * 建立连接成功
	 * @param session
	 * @throws Exception
	 */
	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		this.session = session; // 处理连接后保存session
		log.info("WebSocket 连接建立成功！");
	}

	/**
	 * 接收消息
	 * @param session
	 * @param message
	 * @throws Exception
	 */
	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) {
		StopWatch messageWatch = new StopWatch();
		messageWatch.start();
		String payload = null;

		try {
			// 过滤报价和深度数据
			payload = message.getPayload();
//			log.info("接收 websocket 消息：{}", payload);
			boolean validObject = JSONObject.isValidObject(payload);
			if (validObject) {
				JSONObject payloadJson = JSONObject.parseObject(payload);
				if (payloadJson.containsKey("header")) {
					JSONObject headerJson = payloadJson.getJSONObject("header");
					if (headerJson.containsKey("msgId") && (headerJson.getString("msgId").equals("symbol") || headerJson.getString("msgId").equals("depth"))) {
						if (payloadJson.containsKey("body")) {
							syncTime = System.currentTimeMillis();
							// 判断是深度成交还是一口价成交，并返回组装的数据
							Boolean isDepth = headerJson.getString("msgId").equals("depth");

							// JSON解析
							JSONObject priceInfo = analysis(payloadJson, isDepth);
							if (priceInfo.containsKey("symbol") && priceInfo.containsKey("accountGroupId")) {
								String symbol = priceInfo.getString("symbol");
								String accountGroupId = priceInfo.getString("accountGroupId");
								String topicKey = (Boolean.TRUE.equals(isDepth) ? "/000000/depth/" : "/000000/symbol/") + symbol + "/" + accountGroupId;
								topicLastQuoteTimeMap.put(topicKey, System.currentTimeMillis());
								BigDecimal historyBuy = historyBuyMap.get(symbol + "-" + accountGroupId + "-buy");
								BigDecimal historySell = historySellMap.get(symbol + "-" + accountGroupId + "-sell");

								JSONObject priceJson = null;
								BigDecimal buyPrice = null;
								BigDecimal sellPrice = null;
								if (isDepth && priceInfo.containsKey("bids") && priceInfo.containsKey("asks")) {
									JSONArray bidsData = priceInfo.getJSONArray("bids");
									JSONArray asksData = priceInfo.getJSONArray("asks");
									if (bidsData != null && !bidsData.isEmpty() && asksData != null && !asksData.isEmpty()) {
										priceJson = new JSONObject();
										priceJson.put("buy", bidsData);
										priceJson.put("sell", asksData);
										priceJson.put("id", null);

										buyPrice = bidsData.getJSONObject(0).getBigDecimal("price");
										sellPrice = asksData.getJSONObject(0).getBigDecimal("price");
									}
								} else if (priceInfo.containsKey("priceData")) {
									JSONObject priceData = priceInfo.getJSONObject("priceData");
									priceJson = new JSONObject();
									priceJson.put("buy", JSON.parseArray("[{\"price\":" + priceData.getString("buy") + ",\"amount\":" + Integer.MAX_VALUE + "}]"));
									priceJson.put("sell", JSON.parseArray("[{\"price\":" + priceData.getString("sell") + ",\"amount\":" + Integer.MAX_VALUE + "}]"));
									priceJson.put("id", priceData.getString("id"));

									buyPrice = priceData.getBigDecimal("buy");
									sellPrice = priceData.getBigDecimal("sell");
								}
								if (buyPrice != null && sellPrice != null && priceJson != null
									&& (historyBuy == null || historySell == null || historyBuy.compareTo(buyPrice) != 0 || historySell.compareTo(sellPrice) != 0)) {
									StopWatch orderLimit = new StopWatch();
									orderLimit.start();
									orderLimitListener.orderLimitThread(priceJson, symbol, accountGroupId);
									orderLimit.stop();

									StopWatch orderProfit = new StopWatch();
									orderProfit.start();
									Integer count = orderMarginListener.orderProfitThread(buyPrice, sellPrice, symbol, accountGroupId);
									orderProfit.stop();

									if (OrderMarginListenerImpl.orderProfitThreadPool.getQueue().size() > 100)
										log.info("{}-{}: {}, {} 【委托单】：{}, 【持仓单】：{}, {} 秒, 线程数：{} - {} - {}, 队列数：{}", symbol, accountGroupId, buyPrice, sellPrice, orderLimit.getTotalTimeSeconds(), count, orderProfit.getTotalTimeSeconds(),
											OrderMarginListenerImpl.orderProfitThreadPool.getActiveCount(), OrderMarginListenerImpl.orderProfitThreadPool.getPoolSize(), OrderMarginListenerImpl.orderProfitThreadPool.getLargestPoolSize(),
											OrderMarginListenerImpl.orderProfitThreadPool.getQueue().size());
								}
								if (buyPrice != null) {
									historyBuyMap.put(symbol + "-" + accountGroupId + "-buy", buyPrice);
								}
								if (sellPrice != null) {
									historySellMap.put(symbol + "-" + accountGroupId + "-sell", sellPrice);
								}
							}
						}
					}
				}
			}
		} catch (Exception e) {
			log.error("WS接收消息处理异常：{}, 消息： {}", e, payload);
		}

		messageWatch.stop();
		if (messageWatch.getTotalTimeSeconds() > 1)
			log.info("接收行情处理时间：{} 秒, {}", messageWatch.getTotalTimeSeconds(), payload);
	}

	/**
	 * 解析数据
	 * @param payloadJson
	 * @param isDepth
	 */
	private JSONObject analysis(JSONObject payloadJson, Boolean isDepth) {
		JSONObject priceInfo = new JSONObject();

		String topicBodyStr = payloadJson.getString("body");
		String[] topicBodySplit = topicBodyStr.split(",");
		if (isDepth && topicBodySplit.length == 6) {
//			priceInfo.put("quoteSource", topicBodySplit[2]);
			priceInfo.put("symbol", topicBodySplit[3]);
			priceInfo.put("accountGroupId", topicBodySplit[4]);
			priceInfo.put("ts", topicBodySplit[5]);
			// asks
			JSONArray asks = new JSONArray();
			String[] askSplit = topicBodySplit[0].split(";");
			if (askSplit.length > 0) {
				for (String askVal : askSplit) {
					String[] valSplit = askVal.split("_");
					if (valSplit.length == 2) {
						JSONObject askJson = new JSONObject();
						askJson.put("price", valSplit[0]);
						askJson.put("amount", valSplit[1]);
						asks.add(askJson);
					}
				}
				priceInfo.put("asks", asks);
			}
			// bids
			JSONArray bids = new JSONArray();
			String[] bidSplit = topicBodySplit[1].split(";");
			if (bidSplit.length > 0) {
				for (String bidVal : bidSplit) {
					String[] valSplit = bidVal.split("_");
					if (valSplit.length == 2) {
						JSONObject bidJson = new JSONObject();
						bidJson.put("price", valSplit[0]);
						bidJson.put("amount", valSplit[1]);
						bids.add(bidJson);
					}
				}
				priceInfo.put("bids", bids);
			}
		} else if (!isDepth && topicBodySplit.length == 8){
//			priceInfo.put("quoteSource", topicBodySplit[5]);
			priceInfo.put("symbol", topicBodySplit[6]);
			priceInfo.put("accountGroupId", topicBodySplit[7]);
			// priceData
			JSONObject priceData = new JSONObject();
			priceData.put("id", topicBodySplit[0]);
			priceData.put("buy", topicBodySplit[1]);
			priceData.put("buySize", topicBodySplit[2]);
			priceData.put("sell", topicBodySplit[3]);
			priceData.put("sellSize", topicBodySplit[4]);
			priceInfo.put("priceData", priceData);
		}

		return priceInfo;
	}

	/**
	 * 检查已订阅但长时间未收到推送的品种，若行情缓存表明该品种当前有活跃行情，则自动补发订阅
	 */
	void resubscribeStaleTopicsIfMarketActive(long nowMs) {
		if (bladeRedis == null || SubscribeMarketCron.symbolOldSet.isEmpty()) {
			return;
		}
		for (String topic : SubscribeMarketCron.symbolOldSet) {
			if (topic == null) {
				continue;
			}
			long lastQuote = topicLastQuoteTimeMap.getOrDefault(topic, 0L);
			if (nowMs - lastQuote < QUOTE_STALE_MS) {
				continue;
			}
			long lastResub = topicResubscribeTimeMap.getOrDefault(topic, 0L);
			if (nowMs - lastResub < RESUBSCRIBE_COOLDOWN_MS) {
				continue;
			}
			if (hasActiveMarketQuote(topic, nowMs)) {
				log.warn("订阅主题 {} 超过 {}ms 未收到行情推送且 Redis 存在活跃行情，自动重新订阅", topic, QUOTE_STALE_MS);
				sendSubscribe(topic, false);
			}
		}
	}

	private boolean hasActiveMarketQuote(String topic, long nowMs) {
		String[] parts = topic.split("/");
		// 期望格式: /000000/{symbol|depth}/{symbol}/{accountGroupId}
		if (parts.length < 5) {
			return false;
		}
		String channel = parts[2];
		String fieldKey = parts[3] + "-" + parts[4];
		String redisHashKey = "depth".equals(channel) ? RedisKey.MARKET_SPREAD_DEPTH : RedisKey.MARKET_SPREAD_PRICE;
		try {
			Object cached = bladeRedis.getHashOps().get(redisHashKey, fieldKey);
			if (cached == null) {
				return false;
			}
			String raw = cached.toString();
			if (!JSONObject.isValidObject(raw)) {
				return true;
			}
			JSONObject json = JSONObject.parseObject(raw);
			Long ts = json.getLong("ts");
			if (ts == null && json.containsKey("priceData")) {
				JSONObject pd = json.getJSONObject("priceData");
				if (pd != null) {
					ts = pd.getLong("ts");
				}
			}
			// 若能解析出时间戳，仅在行情 5 分钟内活跃时补订阅，排除休市/停更品种
			return ts == null || (nowMs - ts) <= 300_000L;
		} catch (Exception e) {
			log.debug("检查主题 {} 活跃行情失败: {}", topic, e.getMessage());
			return false;
		}
	}

}
