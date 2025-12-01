package org.trade.core.serviceUtils;

import com.alibaba.fastjson.JSONObject;
import org.trade.core.entity.*;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.vo.save.OrderCreateVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易验证码 服务类
 */
public interface ITradeValidateService {

	/**
	 * 基础信息验证
	 * @param account
	 * @param accountGroup
	 * @param symbol
	 * @param symbolConf
	 * @param priceJson
	 * @return
	 */
	void baseInfoValidate(AccountEntity account, AccountGroupEntity accountGroup, SymbolsEntity symbol, SymbolConfEntity symbolConf, JSONObject priceJson);

	/**
	 * 验证下单条件
	 * @param orderCreate
	 * @param account
	 * @param accountGroup
	 * @param symbol
	 * @param priceJson
	 * @param symbolConf
	 * @return
	 */
	void validate(OrderCreateVO orderCreate, AccountEntity account,
							  AccountGroupEntity accountGroup, SymbolsEntity symbol, JSONObject priceJson, SymbolConfEntity symbolConf);

	/**
	 * 判断交易时间和假期
	 * @param orderType
	 * @param orderCreateReason
	 * @param symbol
	 * @param symbolConf
	 */
	void tradeTimeValidate(OrderType orderType, OrderCreateReason orderCreateReason, String symbol, SymbolConfEntity symbolConf);

	/**
	 * 止盈止损限价和停损级别校验
	 * @param tradeDirection
	 * @param stopLoss
	 * @param takeProfit
	 * @param contrastPrice
	 * @param limitStopLevel
	 */
	void stopValidate(TradeDirection tradeDirection, BigDecimal stopLoss, BigDecimal takeProfit, BigDecimal contrastPrice, BigDecimal limitStopLevel);

	/**
	 * 限价设置校验
	 * @param orderType
	 * @param limitPrice
	 * @param contrastPrice
	 * @param limitStopLevel
	 * @param symbolDecimal
	 * @return
	 */
	BigDecimal limitValidate(OrderType orderType, BigDecimal limitPrice, BigDecimal contrastPrice, BigDecimal limitStopLevel, Integer symbolDecimal);

	/**
	 * 验证止盈单、止损单限制
	 * @param orderTypeConf
	 * @param stopLoss
	 * @param takeProfit
	 * @return
	 */
	List<String> validateStopLimit(String orderTypeConf, BigDecimal stopLoss, BigDecimal takeProfit);

	/**
	 * 匹配浮动杠杆等级限制
	 * @param floatLeverage
	 * @param totalVolume
	 * @param totalNominal
	 * @param leverageMultiple
	 * @return
	 */
	void floatLeverGrade(JSONObject floatLeverage, BigDecimal totalVolume, BigDecimal totalNominal, BigDecimal leverageMultiple);

}
