package org.trade.core.serviceUtils;

import com.alibaba.fastjson.JSONObject;

import java.math.BigDecimal;

/**
 * 盈亏统计
 */
public interface IProfitService {

	/**
	 * 持仓订单-报价&盈亏
	 * @param asgoArrayStr
	 * @return
	 */
	JSONObject bgaOrderPriceProfit(String asgoArrayStr);

}
