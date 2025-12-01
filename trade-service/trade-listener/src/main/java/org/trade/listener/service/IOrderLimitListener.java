package org.trade.listener.service;

import com.alibaba.fastjson.JSONObject;

/**
 * 订单限价监听 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IOrderLimitListener {

	/**
	 * 订单限价处理线程
	 * @param priceInfo
	 * @param symbol
	 * @param accountGroupId
	 */
	void orderLimitThread(JSONObject priceInfo, String symbol, String accountGroupId);

}
