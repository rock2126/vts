package org.trade.listener.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IRedisService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * redis 服务实现类
 */
@Slf4j
@Service
public class RedisServiceImpl implements IRedisService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private RedisScript orderLimitTrigger;
//	@Autowired
//	private RedisScript updateProfit;
	@Autowired
	private RedisScript deleteBagOrder;

	@Override
	public List<String> getKeys(String key) {
		List<String> orderKeys = bladeRedis.getRedisTemplate().execute((RedisCallback<List<String>>) connection -> {
			List<String> keys = new ArrayList<>();
			Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().count(Integer.MAX_VALUE).match(key + ":*").build());
			while (cursor.hasNext()) {
				keys.add(new String(cursor.next()));
			}
			return keys;
		});
		return orderKeys;
	}

//	@Override
//	public Boolean updateProfit(MarginType marginType, String symbol, Long tradeAccountId, Long accountGroupId, Long bagOrderId, BigDecimal profit) {
//		// redis原子性
//		String redisKey = marginType == MarginType.ISOLATED_MARGIN ? RedisKey.BAG_ORDER_ISOLATED : RedisKey.BAG_ORDER_CROSS;
//		redisKey = redisKey + ":" + tradeAccountId;
//		String bagOrderKey = symbol + ":" + accountGroupId + ":" + bagOrderId;
//		// redis原子性，先判断是否存在再更新
//		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(updateProfit,
//			new ArrayList<String>(Arrays.asList(redisKey, bagOrderKey)), profit);
//		return execute;
//	}

	@Override
	public Boolean orderLimitTrigger(String addOrderKey, String removeOrderKey, Object value, double score) {
		// redis原子性
		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(orderLimitTrigger,
			new ArrayList<String>(Arrays.asList(addOrderKey, removeOrderKey)), value, score);
		return execute;
	}

	@Override
	public Boolean deleteBagOrder(BagOrderEntity bagOrder) {
		// redis原子性
		String redisOrderKey = RedisKey.BAG_ORDER_ORDERS + ":" + bagOrder.getSymbol() + ":" + bagOrder.getAccountGroupId();
		String hashOrderKey = String.valueOf(bagOrder.getId());

		String redisAccountKey = bagOrder.getMarginType() == MarginType.ISOLATED_MARGIN ? RedisKey.BAG_ORDER_ISOLATED : RedisKey.BAG_ORDER_CROSS;
		redisAccountKey = redisAccountKey + ":" + bagOrder.getTradeAccountId();
		String hashAccountKey = bagOrder.getSymbol() + ":" + bagOrder.getAccountGroupId() + ":" + bagOrder.getId();

//		String redisMarginKey = bagOrder.getMarginType() == MarginType.ISOLATED_MARGIN ? RedisKey.MARGIN_ISOLATED_HIGH_SORT : RedisKey.MARGIN_CROSS_HIGH_SORT;
//		Long marginValue = bagOrder.getMarginType() == MarginType.ISOLATED_MARGIN ? bagOrder.getId() : bagOrder.getTradeAccountId();

		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(deleteBagOrder,
			new ArrayList<String>(Arrays.asList(redisOrderKey, hashOrderKey, redisAccountKey, hashAccountKey)));

		// 移除本地缓存
		StaticCache.removeBagOrder(redisOrderKey, hashOrderKey, bagOrder.getMarginType(), bagOrder.getTradeAccountId());
		return execute;
	}

}
