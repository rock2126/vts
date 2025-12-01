package org.trade.listener.service;

import org.trade.core.enums.MarginType;
import org.trade.core.enums.TradeDirection;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 订单 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IOrderService {

	/**
	 * 计算盈亏
	 * @param id
	 * @param tradeAccountId
	 * @param accountGroupId
	 * @param symbol
	 * @param buySell
	 * @param marginType
	 * @param startPrice
	 * @param orderVolume
	 * @param handlingFees
	 * @param interestFees
	 * @param contractSize
	 * @param profitCurrency
	 * @param sellPrice
	 * @param buyPrice
	 */
	void profitOrLoss(Long id, Long tradeAccountId, Long accountGroupId, String symbol, TradeDirection buySell, MarginType marginType, BigDecimal startPrice, BigDecimal orderVolume,
					  BigDecimal handlingFees, BigDecimal interestFees, Integer contractSize, String profitCurrency, BigDecimal sellPrice, BigDecimal buyPrice);

	/**
	 * 统计交易账户盈亏
	 * @param accountId
	 * @return
	 */
	BigDecimal getAccountProfit(Long accountId);

	/**
	 * 统计账号全仓盈亏
	 * @param accountId
	 * @return
	 */
	BigDecimal getAccountCrossProfit(Long accountId);

	/**
	 * 统计账号逐仓盈亏
	 * @param accountId
	 * @return
	 */
	BigDecimal getAccountIsolatedProfit(Long accountId);

	/**
	 * 按用户保证金比例强制平仓 【全仓】
	 * @param accountId
	 */
	void marginRatioCross(Long accountId);

	/**
	 * 按订单保证金比例强制平仓 【逐仓】
	 * @param accountId
	 * @param redisHashKey
	 * @param orderIsolatedProfit
	 */
	void marginRatioIsolated(Long accountId, String redisHashKey, BigDecimal orderIsolatedProfit);

	/**
	 * 持仓订单静态资源初始化
	 */
	void bagOrderStaticInit();

}
