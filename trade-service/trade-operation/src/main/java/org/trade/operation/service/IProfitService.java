package org.trade.operation.service;

import java.math.BigDecimal;

/**
 * 盈亏统计
 */
public interface IProfitService {

	/**
	 * 交易账号盈亏
	 * @param accountId
	 * @return
	 */
	BigDecimal accountProfit(Long accountId);

	/**
	 * 客户盈亏
	 * @param clientId
	 * @return
	 */
	BigDecimal clientProfit(Long clientId);

	/**
	 * 交易品种盈亏
	 * @param symbol
	 * @return
	 */
	BigDecimal symbolProfit(String symbol);

	/**
	 * 平台盈亏
	 * @return
	 */
	BigDecimal platformProfit();
}
