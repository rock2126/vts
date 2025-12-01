package org.trade.listener.service;

import com.alibaba.fastjson.JSONObject;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.TradeDirection;

import java.math.BigDecimal;
import java.util.List;

/**
 * redis 服务类
 */
public interface IRedisService {

	/**
	 * 获取redis中keys
	 * @return
	 */
	List<String> getKeys(String key);

	/**
	 * 更新盈亏
	 * @param marginType
	 * @param symbol
	 * @param tradeAccountId
	 * @param accountGroupId
	 * @param bagOrderId
	 * @param profit
	 * @return
	 */
//	Boolean updateProfit(MarginType marginType, String symbol, Long tradeAccountId, Long accountGroupId, Long bagOrderId, BigDecimal profit);

	/**
	 * 停损限价单触发
	 * @param addOrderKey
	 * @param removeOrderKey
	 * @param value
	 * @param score
	 * @return
	 */
	Boolean orderLimitTrigger(String addOrderKey, String removeOrderKey, Object value, double score);

	/**
	 * 删除持仓
	 * @param bagOrder
	 * @return
	 */
	Boolean deleteBagOrder(BagOrderEntity bagOrder);

}
