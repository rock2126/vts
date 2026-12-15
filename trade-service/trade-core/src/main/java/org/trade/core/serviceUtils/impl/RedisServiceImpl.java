package org.trade.core.serviceUtils.impl;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.constant.TradeCoreRedisKey;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;
import org.trade.core.mapper.BagOrderMapper;
import org.trade.core.serviceUtils.IRedisService;
import org.trade.core.service.ListenerCacheSyncService;

import java.math.BigDecimal;
import java.util.*;

/**
 * redis 操作 服务实现类
 */
@Service
public class RedisServiceImpl implements IRedisService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private RedisScript updateLimitOrder;
	@Autowired
	private RedisScript updateBagOrder;
	@Autowired
	private RedisScript deleteBagOrder;
	@Autowired
	private RedisScript orderBaseInfo;
	@Autowired
	private BagOrderMapper bagOrderMapper;
	@Autowired
	private ListenerCacheSyncService listenerCacheSyncService;

	@Override
	public JSONObject getPriceJson(String hashKey) {
		// 获取行情价格
		Object spreadPriceObj = bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_PRICE, hashKey);
		Assert.notNull(spreadPriceObj, I18nUtil.language("validate.get_price_failed"));
		JSONObject spreadPriceJson = JSON.parseObject(spreadPriceObj.toString());
		JSONObject priceJson = spreadPriceJson.getJSONObject("priceData");
		return priceJson;
	}

	@Override
	public JSONObject getPriceJsonReturn(String hashKey) {
		// 获取行情价格
		Object spreadPriceObj = bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_PRICE, hashKey);
		if (spreadPriceObj == null) return null;
		JSONObject spreadPriceJson = JSON.parseObject(spreadPriceObj.toString());
		return spreadPriceJson;
	}

	@Override
	public JSONObject getDepthJson(String hashKey) {
		Object depthObj = bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_DEPTH, hashKey);
		JSONObject depthJson = JSON.parseObject(String.valueOf(depthObj));
		return depthJson;
	}

	@Override
	public BigDecimal getPrice(String hashKey, TradeDirection tradeDirection) {
		JSONObject priceJson = getPriceJson(hashKey);
		BigDecimal price = tradeDirection == TradeDirection.BUY ? priceJson.getBigDecimal("sell") : priceJson.getBigDecimal("buy");
		return price;
	}

	@Override
	public Boolean addLimitOrder(OrdersEntity limitOrder, Long accountGroupId) {
		String redisKey = TradeCoreRedisKey.getRedisKey(limitOrder.getType());
		bladeRedis.getZSetOps().add( redisKey + ":" + limitOrder.getSymbol() + ":" + accountGroupId  + ":" + limitOrder.getBuySell().name().toLowerCase(),
			String.valueOf(limitOrder.getId()), limitOrder.getLimitPrice().doubleValue());
		return true;
	}

	@Override
	public Boolean updateLimitOrder(OrdersEntity limitOrder, Long accountGroupId) {
		// redis原子性
		// 1、判断key是否存在 2、存在则更新
		String redisKey = TradeCoreRedisKey.getRedisKey(limitOrder.getType());
		redisKey = redisKey + ":" + limitOrder.getSymbol() + ":" + accountGroupId  + ":" + limitOrder.getBuySell().name().toLowerCase();
		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(updateLimitOrder,
			new ArrayList<String>(Arrays.asList(redisKey)), String.valueOf(limitOrder.getId()), limitOrder.getLimitPrice().doubleValue());
		return execute;
	}

	@Override
	public Boolean deleteLimitOrder(OrdersEntity limitOrder, Long accountGroupId) {
		String redisKey = TradeCoreRedisKey.getRedisKey(limitOrder.getType());
		bladeRedis.getZSetOps().remove(redisKey + ":" + limitOrder.getSymbol() + ":" + accountGroupId + ":" + limitOrder.getBuySell().name().toLowerCase(),
			String.valueOf(limitOrder.getId()));
		return true;
	}

	@Override
	public Boolean updateBagOrder(BagOrderEntity bagOrder) {
		// redis原子性
		String redisOrderKey = RedisKey.BAG_ORDER_ORDERS + ":" + bagOrder.getSymbol() + ":" + bagOrder.getAccountGroupId();
		String hashOrderKey = String.valueOf(bagOrder.getId());

		String redisAccountKey = bagOrder.getMarginType() == MarginType.ISOLATED_MARGIN ? RedisKey.BAG_ORDER_ISOLATED : RedisKey.BAG_ORDER_CROSS;
		redisAccountKey = redisAccountKey + ":" + bagOrder.getTradeAccountId();
		String hashAccountKey = bagOrder.getSymbol() + ":" + bagOrder.getAccountGroupId() + ":" + bagOrder.getId();

		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(updateBagOrder,
			new ArrayList<String>(Arrays.asList(redisOrderKey, hashOrderKey, redisAccountKey, hashAccountKey)), bagOrder);

		// 更新Listener本地缓存
		listenerCacheSyncService.enqueue(bagOrder, redisOrderKey, hashOrderKey);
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

		Boolean execute = (Boolean) bladeRedis.getRedisTemplate().execute(deleteBagOrder,
			new ArrayList<String>(Arrays.asList(redisOrderKey, hashOrderKey, redisAccountKey, hashAccountKey)));

		// 移除Listener本地缓存
		listenerCacheSyncService.enqueue(bagOrder, redisOrderKey, hashOrderKey);
		return execute;
	}

	/**
	 * 创建订单基础信息查询
	 * @param accountId
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	@Override
	public Object orderBaseInfo(Long accountId, Long accountGroupId, String symbol) {
		String accountKey = RedisKey.ACCOUNT_INFO + "::" + accountId; 						// 交易账户
		String accountGroupKey = RedisKey.ACCOUNT_GROUP_INFO + "::" + accountGroupId; 		// 交易账户组
		String symbolKey = RedisKey.SYMBOL_INFO + "::" + symbol;							// 交易品种
		// 交易品种配置
		String symbolConfKey = RedisKey.TRADE_GROUP_SYMBOL_CONF;
		String symbolConfHash = symbol + "-" + accountGroupId;
		// 行情价格
		String priceKey = RedisKey.MARKET_SPREAD_PRICE;
		String priceHash = symbol + "-" + accountGroupId;

		Object execute = bladeRedis.getRedisTemplate().execute(orderBaseInfo,
			new ArrayList<String>(Arrays.asList(accountKey, accountGroupKey, symbolKey, symbolConfKey, symbolConfHash, priceKey, priceHash))).toString();

		return execute;
	}

	/**
	 * 查询持仓
	 * @param symbol
	 * @param accountGroupId
	 * @param bagOrderId
	 * @return
	 */
	@Override
	public BagOrderEntity getBagOrder(String symbol, Long accountGroupId, Long bagOrderId) {
		// redis原子性
		String redisOrderKey = RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":" + accountGroupId;
		String hashOrderKey = String.valueOf(bagOrderId);
		BagOrderEntity bagOrder = (BagOrderEntity) bladeRedis.getHashOps().get(redisOrderKey, hashOrderKey);

		// 去数据库查询
//		if (bagOrder == null) {
//			BagOrderEntity bagOrderDb = bagOrderMapper.selectById(bagOrderId);
//			if (bagOrderDb.getStatus() == BagOrderStatus.BAG) {
//				bagOrder = bagOrderDb;
//				updateBagOrder(bagOrder);
//			}
//		}

		return bagOrder;
	}

	/**
	 * 查询用户全仓持仓单
	 * @param accountId
	 * @return
	 */
	@Override
	public List<Object> getBagOrderCross(Long accountId) {
		String redisAccountKey = RedisKey.BAG_ORDER_CROSS + ":" + accountId;
		List<Object> bagOrderCrossList = bladeRedis.getHashOps().values(redisAccountKey);
		return bagOrderCrossList;
	}

	/**
	 * 查询用户逐仓持仓单
	 * @param accountId
	 * @return
	 */
	@Override
	public List<Object> getBagOrderIsolated(Long accountId) {
		String redisAccountKey = RedisKey.BAG_ORDER_ISOLATED + ":" + accountId;
		List<Object> bagOrderIsolatedList = bladeRedis.getHashOps().values(redisAccountKey);
		return bagOrderIsolatedList;
	}

	@Override
	public BagOrderEntity getNettingBagOrder(Long accountId, Long accountGroupId, String symbol, MarginType marginType) {
		List<Object> bagOrders = marginType == MarginType.ISOLATED_MARGIN
			? getBagOrderIsolated(accountId)
			: getBagOrderCross(accountId);
		for (Object value : bagOrders) {
			BagOrderEntity bagOrder = (BagOrderEntity) value;
			if (bagOrder.getStatus() == BagOrderStatus.BAG
				&& Objects.equals(bagOrder.getAccountGroupId(), accountGroupId)
				&& Objects.equals(bagOrder.getSymbol(), symbol)
				&& bagOrder.getMode() == OrderMode.NETTING
				&& bagOrder.getMarginType() == marginType) {
				return bagOrder;
			}
		}
		return null;
	}

	/**
	 * 查询用户逐仓+全仓数量
	 * @param accountId
	 * @return
	 */
	@Override
	public long getBagOrderSize(Long accountId) {
		// 全仓订单数量
		String bagOrderCrossKey = RedisKey.BAG_ORDER_CROSS + ":" + accountId;
		long bagOrderCrossSize = bladeRedis.getHashOps().size(bagOrderCrossKey);
		// 逐仓订单数量
		String bagOrderIsolatedKey = RedisKey.BAG_ORDER_ISOLATED + ":" + accountId;
		long bagOrderIsolatedSize = bladeRedis.getHashOps().size(bagOrderIsolatedKey);
		return bagOrderIsolatedSize + bagOrderCrossSize;
	}
}
