package org.trade.core.serviceUtils;

import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.TradeRecordsEntity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 保证金 服务类
 *
 * @author trade
 * @since 2024-05-07
 */
public interface IMarginService {

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice);

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConf
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice);

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate);

	/**
	 * 计算单笔订单基础保证金（支持指定账户结算货币）
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConfStr, startAvgPrice, symbolMarginExchangeRate);
	}

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConf
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice, String symbolMarginExchangeRate);

	/**
	 * 计算单笔订单基础保证金（支持指定账户结算货币）
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConf
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConf, startAvgPrice, symbolMarginExchangeRate);
	}

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param baseMargin
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice);

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param baseMargin
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate);

	/**
	 * 根据订单基础保证金计算下单手数（支持指定账户结算货币）
	 * @param baseMargin
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		return baseMarginComputeVolume(baseMargin, leverageMultiple, symbolConfStr, startAvgPrice, symbolMarginExchangeRate);
	}

	/**
	 * 统计账户逐仓保证金
	 * @param accountId
	 * @return
	 */
	BigDecimal accountIsolatedMargin(Long accountId);

	/**
	 * 统计账户逐仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @return
	 */
	BigDecimal accountIsolatedMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList);

	/**
	 * 统计账户逐仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	BigDecimal accountIsolatedMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList, String symbolMarginExchangeRate);

	/**
	 * 统计账户全仓保证金
	 * @param accountId
	 * @return
	 */
	BigDecimal accountCrossMargin(Long accountId);

	/**
	 * 统计账户全仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @return
	 */
	BigDecimal accountCrossMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList);

	/**
	 * 统计账户全仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	BigDecimal accountCrossMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList, String symbolMarginExchangeRate);

}
