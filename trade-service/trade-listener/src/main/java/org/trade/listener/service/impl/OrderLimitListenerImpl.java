package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.enums.TradeDirection;
import org.trade.listener.service.IOrderLimitListener;
import org.trade.listener.service.IRedisService;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 订单限价监听 服务实现类
 */
@Slf4j
@Service
public class OrderLimitListenerImpl implements IOrderLimitListener {

	public static ThreadPoolExecutor orderLimitThreadPool = new ThreadPoolExecutor(
		5, 10, 100, TimeUnit.SECONDS, new LinkedBlockingQueue<>(10000));

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	/**
	 * 订单限价处理线程
	 * @param priceInfo
	 * @param symbol
	 * @param accountGroupId
	 */
	@Override
	public void orderLimitThread(JSONObject priceInfo, String symbol, String accountGroupId) {
		List<String> orderKeys = redisService.getKeys("trade:order");
		for (String orderKey : orderKeys) {
			// orderKey.indexOf 第二个参数是开始查找的下标
			String orderTypeKey = orderKey.substring(0, orderKey.indexOf(":", 12));
			String orderInfoKey = orderKey.substring(orderKey.indexOf(":", 12) + 1);
			String[] orderInfoKeyArray = orderInfoKey.split(":");

			if (orderInfoKeyArray.length == 3 && orderInfoKeyArray[0].equals(symbol) && orderInfoKeyArray[1].equals(accountGroupId)) {
				// 线程处理逻辑
				JSONObject finalPriceJson = priceInfo;
				orderLimitThreadPool.execute(() -> {
					if (RedisKey.ORDER_LIMIT.equals(orderTypeKey) || RedisKey.ORDER_TAKE_PROFIT.equals(orderTypeKey)
						|| RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							limitOrderBuy(finalPriceJson, TradeDirection.BUY, orderKey);			// 限价单【买】|| 止盈单【买】 || 停损限价单【买】（已触发）
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							limitOrderSell(finalPriceJson, TradeDirection.SELL, orderKey);			// 限价单【卖】 || 止盈单【卖】 || 停损限价单【卖】（已触发）
						}
					} else if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey) || RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							stopLossLimitOrderBuy(finalPriceJson, TradeDirection.BUY, orderKey);		// 停损限价单【买】（未触发） || 停损市价单【买】
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							stopLossLimitOrderSell(finalPriceJson, TradeDirection.SELL, orderKey);	// 停损限价单【卖】（未触发） || 停损市价单【卖】
						}
					} else if (RedisKey.ORDER_STOP_LOSS.equals(orderTypeKey)) {
						if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.BUY.name())) {
							limitOrderSell(finalPriceJson, TradeDirection.BUY, orderKey);	// 止损单【买】
						} else if (orderInfoKeyArray[2].equalsIgnoreCase(TradeDirection.SELL.name())) {
							limitOrderBuy(finalPriceJson, TradeDirection.SELL, orderKey);		// 止损单【卖】
						}
					}
				});
			}
		}
	}

	/**
	 * 限价单【买】 & 止盈单【买】 & 止损单【卖】 & 止损限价买入单【已触发】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void limitOrderBuy(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价买取卖价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的限价单【买】 价格从高到低 ，分数大于当前价格则说明可以成交
			Set<ZSetOperations.TypedTuple<Object>> limitOrderBuy = bladeRedis.getZSetOps().reverseRangeByScoreWithScores(
				orderKey, price.doubleValue(), Double.MAX_VALUE);

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = limitOrderBuy.iterator();
			while (iterator.hasNext()){
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				orderTrading((String) next.getValue(), orderKey, priceData);
				log.warn("可成交限价单【{}】, value: {}, score: {}, 当前价格【sell】: {}" , orderKey, next.getValue(), next.getScore(), price);
			}
		}
	}

	/**
	 * 限价单【卖】 & 止盈单【卖】 & 止损单【买】 & 止损限价卖出单【已触发】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void limitOrderSell(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价卖取买价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的限价单【卖】 价格从低到高，分数小于于当前价格则说明可以成交
			Set<ZSetOperations.TypedTuple<Object>> limitOrderSell = bladeRedis.getZSetOps().rangeByScoreWithScores(
				orderKey, Double.MIN_VALUE, price.doubleValue());

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = limitOrderSell.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				orderTrading((String) next.getValue(), orderKey, priceData);
				log.warn("可成交限价单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
			}
		}
	}

	/**
	 * 止损限价买入单【买】 & 止损市价买出单【买】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void stopLossLimitOrderBuy(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价买取卖价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");
			// 获取可成交的止损限价买入单 价格从低到高
			Set<ZSetOperations.TypedTuple<Object>> stopLossLimitOrderBuy = bladeRedis.getZSetOps().rangeByScoreWithScores(
				orderKey, Double.MIN_VALUE, price.doubleValue());

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = stopLossLimitOrderBuy.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				// 止损限价买入单 触发成为限价单【买】
				String orderInfoStr = (String) next.getValue();

				String orderTypeKey = orderKey.substring(0, orderKey.indexOf(":", 12));
				if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey)) {
					// Redis原子性, 移除停损限价单（未触发），添加停损限价单（已触发）
					redisService.orderLimitTrigger(orderKey.replace(RedisKey.ORDER_LIMIT_STOP_LOSS, RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER), orderKey
						, orderInfoStr, next.getScore());
					log.warn("已触发的止损限价买入单【{}】, value: {}, score: {}, 当前价格【sell】: {}" , orderKey, next.getValue(), next.getScore(), price);
				} else if (RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
					orderTrading(orderInfoStr, orderKey, null);
					log.warn("可成交止损限价买入单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				}

			}
		}
	}

	/**
	 * 止损限价卖出单【卖】 & 止损市价卖出单【卖】
	 * @param priceData
	 * @param tradeDirection
	 * @param orderKey
	 */
	private void stopLossLimitOrderSell(JSONObject priceData, TradeDirection tradeDirection, String orderKey) {
		// 限价(市价)卖取买价判断成交
		JSONArray priceArray = priceData.getJSONArray(tradeDirection == TradeDirection.BUY ? "sell" : "buy");
		if (priceArray != null && priceArray.size() > 0) {
			JSONObject priceObject = priceArray.getJSONObject(0);
			BigDecimal price = priceObject.getBigDecimal("price");
			String priceId = priceData.getString("id");

			// 获取可成交的止损限价(市价)卖出单 价格从高到低
			Set<ZSetOperations.TypedTuple<Object>> stopLossLimitOrderSell = bladeRedis.getZSetOps().reverseRangeByScoreWithScores(
				orderKey, price.doubleValue(), Double.MAX_VALUE);

			Iterator<ZSetOperations.TypedTuple<Object>> iterator = stopLossLimitOrderSell.iterator();
			while (iterator.hasNext()) {
				ZSetOperations.TypedTuple<Object> next = iterator.next();
				// 止损限价(市价)卖出单 触发成为限价单【卖】
				String orderInfoStr = (String) next.getValue();

				String orderTypeKey = orderKey.substring(0, orderKey.indexOf(":", 12));
				if (RedisKey.ORDER_LIMIT_STOP_LOSS.equals(orderTypeKey)) {
					// Redis原子性, 移除停损限价单（未触发），添加停损限价单（已触发）
					redisService.orderLimitTrigger(orderKey.replace(RedisKey.ORDER_LIMIT_STOP_LOSS, RedisKey.ORDER_LIMIT_STOP_LOSS_TRIGGER), orderKey
						, orderInfoStr, next.getScore());
					log.warn("已触发的止损限价卖出单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				} else if (RedisKey.ORDER_MARKET_STOP_LOSS.equals(orderTypeKey)) {
					orderTrading(orderInfoStr, orderKey, null);
					log.warn("可成交止损市价卖出单【{}】, value: {}, score: {}, 当前价格【buy】: {}", orderKey, next.getValue(), next.getScore(), price);
				}
			}
		}
	}

	/**
	 * 订单成交
	 * @param orderInfoStr
	 * @param limitOrderKey
	 * @param priceData
	 */
	private void orderTrading(String orderInfoStr, String limitOrderKey, JSONObject priceData) {
		JSONObject returnJson = new JSONObject();
		returnJson.put("orderId", orderInfoStr);
		String priceStr = JSON.toJSONString(returnJson);

		// 发送消息队列(成交订单)
		rabbitTemplate.convertAndSend(RabbitMqConstant.CORE_TRADE_ORDER_QUEUE, priceStr);

		// 移除，下次监测不再显示
		bladeRedis.getZSetOps().remove(limitOrderKey, orderInfoStr);
	}

}
