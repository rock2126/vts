package org.trade.listener.job;

import com.alibaba.fastjson2.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.listener.conf.ListenerLeaderElector;
import org.trade.listener.service.IRedisService;
import org.trade.listener.ws.WebSocketService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订阅行情
 */
@Slf4j
@Component
public class SubscribeMarketCron {

	public static Set<String> symbolOldSet = ConcurrentHashMap.newKeySet();
	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private WebSocketService webSocketService;
	@Autowired(required = false)
	private ListenerLeaderElector leaderElector;

	/**
	 * 订阅行情
	 */
	@Scheduled(cron = "0/5 * * * * ? ")	// 从0秒开始，每隔5秒运行一次
	public void syncMarketOnOff(){
		try {
			if (!isLeaderActive()) {
				if (!symbolOldSet.isEmpty()) {
					symbolOldSet.clear();
				}
				return;
			}
			if (webSocketService.isConnected()) {
				Set<String> symbolNewSet = new HashSet<>();
				// 获取限价单、止盈止损单、停损单的品种合集
				List<String> orderKeys = redisService.getKeys("trade:order");
				for (String orderKey : orderKeys) {
					// orderKey.indexOf 第二个参数是开始查找的下标
					String orderInfoKey = orderKey.substring(orderKey.indexOf(":", 12) + 1);
					String[] orderInfoKeyArray = orderInfoKey.split(":");
					if (orderInfoKeyArray.length == 3
						&& orderInfoKeyArray[0] != null && !orderInfoKeyArray[0].equals("null")
						&& orderInfoKeyArray[1] != null && !orderInfoKeyArray[1].equals("null")) {
						// 判断订阅深度还是订阅行情
						String symbolConfStr = (String) bladeRedis.getHashOps().get(RedisKey.TRADE_GROUP_SYMBOL_CONF, orderInfoKeyArray[0] + "-" + orderInfoKeyArray[1]);
						String subscribeHeadStr = "/000000/symbol/";
						if (symbolConfStr != null) {
							try {
								SymbolConfEntity symbolConf = JSON.parseObject(symbolConfStr, SymbolConfEntity.class);
								if (symbolConf.getDepthOfMarket() > 0) subscribeHeadStr = "/000000/depth/";
							} catch (Exception e) {
								log.error("异常 Exception: ", e);
							}
						}
						symbolNewSet.add(subscribeHeadStr + orderInfoKeyArray[0] + "/" + orderInfoKeyArray[1]);
					}
				}
				// 获取全仓、逐仓的品种合集
				List<String> BagOrderKeys = redisService.getKeys(RedisKey.BAG_ORDER_ORDERS);
				for (String bagOrderKey : BagOrderKeys) {
					// orderKey.indexOf 第二个参数是开始查找的下标
					String bagOrderInfoKey = bagOrderKey.substring(bagOrderKey.indexOf(":", 16) + 1);
					String[] bagOrderInfoKeyArray = bagOrderInfoKey.split(":");
					if (bagOrderInfoKeyArray.length == 2
						&& bagOrderInfoKeyArray[0] != null && !bagOrderInfoKeyArray[0].equals("null")
						&& bagOrderInfoKeyArray[1] != null && !bagOrderInfoKeyArray[1].equals("null")) {
						// 判断订阅深度还是订阅行情
						String symbolConfStr = (String) bladeRedis.getHashOps().get(RedisKey.TRADE_GROUP_SYMBOL_CONF, bagOrderInfoKeyArray[0] + "-" + bagOrderInfoKeyArray[1]);
						String subscribeHeadStr = "/000000/symbol/";
						if (symbolConfStr != null) {
							try {
								SymbolConfEntity symbolConf = JSON.parseObject(symbolConfStr, SymbolConfEntity.class);
								if (symbolConf.getDepthOfMarket() > 0) subscribeHeadStr = "/000000/depth/";
							} catch (Exception e) {
								log.error("异常 Exception: ", e);
							}
						}
						symbolNewSet.add(subscribeHeadStr + bagOrderInfoKeyArray[0] + "/" + bagOrderInfoKeyArray[1]);
					}
				}

				// 订阅新品种
				Set<String> subscribeSet = new HashSet<>(symbolNewSet);
				subscribeSet.removeAll(symbolOldSet);
				if (subscribeSet.size() > 0) {
					for (String subscribe : subscribeSet) {
						webSocketService.sendSubscribe(subscribe, false);
					}
				}
				// 取消订阅
				Set<String> cancelSet = new HashSet<>(symbolOldSet);
				cancelSet.removeAll(symbolNewSet);
				if (cancelSet.size() > 0) {
					for (String cancel : cancelSet) {
						webSocketService.sendSubscribe(cancel, true);
					}
				}

				// 赋值新的品种（原地更新线程安全集合，避免替换引用导致并发读丢失）
				if (subscribeSet.size() > 0 || cancelSet.size() > 0) {
					symbolOldSet.removeAll(cancelSet);
					symbolOldSet.addAll(subscribeSet);
				}
			}
		} catch (Exception e) {
			log.error("异常 Exception: ", e);
		}
	}

	private boolean isLeaderActive() {
		return leaderElector == null || leaderElector.tryAcquireOrRenew();
	}

}
