package org.trade.listener.service;

import io.swagger.models.auth.In;

import java.math.BigDecimal;

/**
 * 订单保证金监听 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IOrderMarginListener {

	/**
	 * 订单计算盈亏处理线程
	 * @param buyPrice
	 * @param sellPrice
	 * @param symbol
	 * @param accountGroupId
	 * @return
	 */
	Integer orderProfitThread(BigDecimal buyPrice, BigDecimal sellPrice, String symbol, String accountGroupId);

}
