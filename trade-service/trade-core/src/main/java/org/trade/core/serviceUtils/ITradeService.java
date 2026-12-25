package org.trade.core.serviceUtils;

import com.alibaba.fastjson.JSONObject;
import org.trade.core.dto.BagOrderCreateDTO;
import org.trade.core.dto.SymbolConfDTO;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.*;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.core.enums.WsOrderSyncType;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易 服务类
 */
public interface ITradeService {

	/** -------------------------------------------------------- 成交记录 start -------------------------------------------------------- */

	/**
	 * 创建成交记录
	 * @param bagOrder
	 * @param tradeRecordsCreateDTO
	 * @param priceData
	 * @param verifyPrice
	 * @return
	 */
	List<TradeRecordsEntity> tradeRecordsCreate(BagOrderEntity bagOrder, TradeRecordsCreateDTO tradeRecordsCreateDTO, JSONObject priceData, Boolean verifyPrice);

	/** -------------------------------------------------------- 成交记录 end -------------------------------------------------------- */

	/** -------------------------------------------------------- 处理持仓单 start -------------------------------------------------------- */

	/**
	 * 更新持仓单
	 * @param bagOrder
	 * @param tradeRecordsList
	 * @param bagOrderCreateDTO
	 * @return
	 */
	BagOrderEntity updateBagOrder(BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsList, BagOrderCreateDTO bagOrderCreateDTO);

	/**
	 * 更新持仓单
	 * @param bagOrder
	 * @param tradeRecordsList
	 * @param bagOrderCreateDTO
	 * @param symbolMarginExchangeRate 汇率
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	BagOrderEntity updateBagOrder(BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsList, BagOrderCreateDTO bagOrderCreateDTO, String symbolMarginExchangeRate, String symbolProfitExchangeRate);

	/** -------------------------------------------------------- 处理持仓单 end -------------------------------------------------------- */

	/**
	 * 获取生成成交记录持仓单（注意：开仓情况下成交记录为空）
	 * @param tradeRecordsCreateDTO
	 * @return
	 */
	BagOrderEntity tradeBagOrder(TradeRecordsCreateDTO tradeRecordsCreateDTO);

	/**
	 * 计算盈亏
	 * @param tradeRecord
	 * @param bagOrder
	 * @param price
	 * @param symbolConf
	 * @param symbolProfitExchangeRate
	 * @return
	 */
	BigDecimal profitOrLoss(TradeRecordsEntity tradeRecord, BagOrderEntity bagOrder, BigDecimal price, SymbolConfDTO symbolConf, String symbolProfitExchangeRate);

	/**
	 * 计算盈亏（支持指定账户结算货币）
	 * @param tradeRecord
	 * @param bagOrder
	 * @param price
	 * @param symbolConf
	 * @param symbolProfitExchangeRate
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default BigDecimal profitOrLoss(TradeRecordsEntity tradeRecord, BagOrderEntity bagOrder, BigDecimal price, SymbolConfDTO symbolConf, String symbolProfitExchangeRate, String accountCurrency) {
		return profitOrLoss(tradeRecord, bagOrder, price, symbolConf, symbolProfitExchangeRate);
	}

	/**
	 * 获取汇率
	 * @param exchangeRateJson
	 * @param currency
	 * @param exchangeRateType
	 * @return
	 */
	String exchangeRate(JSONObject exchangeRateJson, String currency, String exchangeRateType);

	/**
	 * 获取汇率（支持指定账户结算货币）
	 * @param exchangeRateJson
	 * @param currency
	 * @param exchangeRateType
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default String exchangeRate(JSONObject exchangeRateJson, String currency, String exchangeRateType, String accountCurrency) {
		return exchangeRate(exchangeRateJson, currency, exchangeRateType);
	}

	/**
	 * 计算交易额
	 * @param contractSize
	 * @param sellPrice
	 * @param totalVolume
	 * @param profitCurrency
	 * @return
	 */
	BigDecimal tradeAmount(Integer contractSize, BigDecimal sellPrice, BigDecimal totalVolume, String profitCurrency);

	/**
	 * 计算交易额（支持指定账户结算货币）
	 * @param contractSize
	 * @param sellPrice
	 * @param totalVolume
	 * @param profitCurrency
	 * @param accountCurrency 账户结算货币（空时默认 USD）
	 * @return
	 */
	default BigDecimal tradeAmount(Integer contractSize, BigDecimal sellPrice, BigDecimal totalVolume, String profitCurrency, String accountCurrency) {
		return tradeAmount(contractSize, sellPrice, totalVolume, profitCurrency);
	}

	/**
	 * 保存持久化交易数据
	 * @param order
	 * @param bagOrder
	 * @param tradeRecordsUpdateList
	 * @param symbolMarginExchangeRate
	 * @param account
	 * @param accountGroup
	 * @return
	 */
	BigDecimal saveTradeData(OrdersEntity order, BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsUpdateList, String symbolMarginExchangeRate, AccountEntity account, AccountGroupEntity accountGroup);

	/**
	 * 保存持久化交易数据 【事务】
	 * @param order
	 * @param bagOrder
	 * @param tradeRecordsUpdateList
	 * @param account
	 * @param moneyRecordsList
	 */
	void saveTradeDataTr(OrdersEntity order, BagOrderEntity bagOrder, List<TradeRecordsEntity> tradeRecordsUpdateList, AccountEntity account, List<MoneyRecordsEntity> moneyRecordsList);

	/**
	 * 委托订单完成后，异步更新委托订单信息
	 * @param order
	 * @param symbolMarginExchangeRate
	 */
	void orderFinishUpdate(OrdersEntity order, String symbolMarginExchangeRate);

	/**
	 * 持仓订单完成后，异步更新持仓订单信息
	 * @param bagOrder
	 * @param symbolMarginExchangeRate
	 */
	void bagOrderFinishUpdate(BagOrderEntity bagOrder, String symbolMarginExchangeRate);

	/**
	 * 订单变更websocket同步
	 * @param accountId
	 * @param wsOrderSyncType
	 */
	void orderWsSync(Long accountId, WsOrderSyncType wsOrderSyncType);

	/**
	 * 成交记录websocket同步
	 * @param accountId
	 * @param tradeRecordsList
	 */
	void tradeWsSync(Long accountId, List<TradeRecordsEntity> tradeRecordsList);

	/**
	 * 交易延迟
	 * @param userId
	 */
	void tradeDelay(Long userId);

}
