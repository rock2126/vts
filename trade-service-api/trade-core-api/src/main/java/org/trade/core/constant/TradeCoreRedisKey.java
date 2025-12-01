package org.trade.core.constant;

import org.springblade.common.constant.RedisKey;
import org.trade.core.enums.OrderType;

/**
 * redis Key
 */
public interface TradeCoreRedisKey {

	/**
	 * 获取 Redis key
	 * @param type
	 * @return
	 */
	static String getRedisKey(OrderType type) {
		String key = RedisKey.ORDER_LIMIT;
		if (type == OrderType.LIMIT_BUY_ORDER || type == OrderType.LIMIT_SELL_ORDER)	// 限价买入单、限价卖出单
			key = RedisKey.ORDER_LIMIT;
		else if (type == OrderType.STOP_LOSS_ORDER)	// 止损单
			key = RedisKey.ORDER_STOP_LOSS;
		else if (type == OrderType.TAKE_PROFIT_ORDER)	// 止盈单
			key = RedisKey.ORDER_TAKE_PROFIT;
		else if (type == OrderType.STOP_LOSS_LIMIT_BUY_ORDER || type == OrderType.STOP_LOSS_LIMIT_SELL_ORDER) // 止损限价买入单、止损限价卖出单
			key = RedisKey.ORDER_LIMIT_STOP_LOSS;
		else if (type == OrderType.STOP_LOSS_MARKET_BUY_ORDER || type == OrderType.STOP_LOSS_MARKET_SELL_ORDER) // 止损市价买入单、止损市价卖出单
			key = RedisKey.ORDER_MARKET_STOP_LOSS;
		return key;
	}

}
