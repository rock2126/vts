package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.enums.*;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IHolidayService;
import org.trade.core.serviceUtils.ITradeService;
import org.trade.core.serviceUtils.ITradeValidateService;
import org.trade.core.utils.QuoteFreshnessValidator;
import org.trade.core.utils.SlowTradeStep;
import org.trade.core.utils.TradeValidateUtils;
import org.trade.core.vo.save.OrderCreateVO;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 交易 服务实现类
 */
@Slf4j
@Service
public class TradeValidateServiceImpl implements ITradeValidateService {


	@Autowired
	private IHolidayService holidayService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private ITradeService tradeService;

	@Value("${vts.trade.max-quote-age-ms:" + QuoteFreshnessValidator.DEFAULT_MAX_QUOTE_AGE_MS + "}")
	private long maxQuoteAgeMs = QuoteFreshnessValidator.DEFAULT_MAX_QUOTE_AGE_MS;

	/**
	 * 基础信息验证
	 * @param account
	 * @param accountGroup
	 * @param symbol
	 * @param symbolConf
	 * @param priceJson
	 */
	@Override
	public void baseInfoValidate(AccountEntity account, AccountGroupEntity accountGroup, SymbolsEntity symbol, SymbolConfEntity symbolConf, JSONObject priceJson) {
		// 查询验证账户
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
		Assert.isTrue(account.getStatus() != AccountStatus.DISABLED, I18nUtil.language("core.account_disable"));
		Assert.isTrue(account.getIsTrade(), I18nUtil.language("core.account_close_trade"));

		// 查询验证账户组
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
		Assert.isTrue(accountGroup.getStatus() == UsableStatus.ENABLE, I18nUtil.language("core.account_group_disable"));
		Assert.isTrue(accountGroup.getEnableConnect(), I18nUtil.language("core.account_group_connect_close"));
		Assert.isTrue(accountGroup.getEnableTrade(), I18nUtil.language("core.account_group_trade_close"));

		// 查询验证品种
		Assert.notNull(symbol, I18nUtil.language("validate.not_null", "symbol"));
		Assert.isTrue(!symbol.getIsDeleted(), I18nUtil.language("core.symbol_already_delete"));
		Assert.isTrue(symbol.getStatus() == UsableStatus.ENABLE, I18nUtil.language("core.symbol_already_disable"));

		// 查询验证交易账号是否可以交易该品种
		Assert.notNull(symbolConf, I18nUtil.language("core.account_group_cannot_trade_symbol"));

		// 获取价格是否成功
		Assert.notNull(priceJson, I18nUtil.language("validate.get_price_failed"));
	}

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
	@Override
	public void validate(OrderCreateVO orderCreate, AccountEntity account,
									  AccountGroupEntity accountGroup, SymbolsEntity symbol, JSONObject priceJson, SymbolConfEntity symbolConf) {
		// 判断交易时间和假期
		tradeTimeValidate(orderCreate.getType(), orderCreate.getCreateReason(), symbol.getSymbol(), symbolConf);

		// 最高报价延迟（校验非空、正数、未来时钟偏移 <= 5s 且未超过 min(quotationDelay, maxQuoteAgeMs)）
		long nowTime = System.currentTimeMillis();
		Long priceTime = QuoteFreshnessValidator.extractTimestamp(priceJson, "id", "ts");
		long allowedAgeMs = QuoteFreshnessValidator.effectiveMaxAgeMs(symbolConf, maxQuoteAgeMs);
		if (!QuoteFreshnessValidator.isTimestampFresh(priceTime, nowTime, allowedAgeMs)) {
			throw new IllegalArgumentException(I18nUtil.language("core.market_delay_pause_trade"));
		}

		// 浮动杠杆模式下，杠杆倍数不能为空
		JSONObject marginConf = JSON.parseObject(symbolConf.getPrepaymentConf());
		if (marginConf.getString("mode").equals("float_leverage")) {    // 浮动杠杆
			Assert.isTrue(orderCreate.getLeverageMultiple()!=null && orderCreate.getLeverageMultiple() > 0, I18nUtil.language("core.float_lever_multiple_not_null"));
		}

		// 判断交易许可
		Assert.isTrue(symbolConf.getTradeLicense() != TradeLicense.DISABLED, I18nUtil.language("core.symbol_prohibit_trade"));
		Assert.isTrue(
			symbolConf.getTradeLicense() == TradeLicense.ENABLE    // 完全访问
				|| (symbolConf.getTradeLicense() == TradeLicense.ONLY_BUY && orderCreate.getBuySell() == TradeDirection.BUY)    // 仅买入
				|| (symbolConf.getTradeLicense() == TradeLicense.ONLY_SELL && orderCreate.getBuySell() == TradeDirection.SELL)  // 仅卖出
				|| (symbolConf.getTradeLicense() == TradeLicense.ONLY_CLOSE && orderCreate.getExecuteOrderId() != null),	// 仅平仓
			I18nUtil.language("core.trade_license")
		);

		// 限价和停损级别校验
		BigDecimal contrastPrice = orderCreate.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("sell") : priceJson.getBigDecimal("buy");
		BigDecimal limitStopLevel = new BigDecimal(symbolConf.getLimitStopLevel()).multiply(new BigDecimal("0.1").pow(symbol.getSymbolDecimal()));
		BigDecimal limitContrastPrice = limitValidate(orderCreate.getType(), orderCreate.getLimitPrice(), contrastPrice, limitStopLevel, symbol.getSymbolDecimal());
		// 止盈止损，买单取买价，卖单取卖价，不需要取反
		if (limitContrastPrice.compareTo(BigDecimal.ZERO) == 0)
			limitContrastPrice = orderCreate.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("buy") : priceJson.getBigDecimal("sell");
		stopValidate(orderCreate.getBuySell(), orderCreate.getStopLoss(), orderCreate.getTakeProfit(), limitContrastPrice, limitStopLevel);

		// 验证订单类型与配置限制订单类型
		List<String> orderTypeList = validateStopLimit(symbolConf.getOrderType(), orderCreate.getStopLoss(), orderCreate.getTakeProfit());
		// 匹配订单类型和限制订单类型
		Assert.isTrue(orderTypeList.contains(orderCreate.getType().getCode()), I18nUtil.language("core.account_not_create_type_order"));

		// 判断最大最小交易量限制
		Assert.isTrue(
			orderCreate.getOrderVolume().compareTo(symbolConf.getMaxTrade()) <= 0
				&& orderCreate.getOrderVolume().compareTo(symbolConf.getMinTrade()) >= 0
				&& (symbolConf.getTradeStep() == null || symbolConf.getTradeStep().signum() <= 0
					|| orderCreate.getOrderVolume().subtract(symbolConf.getMinTrade()).remainder(symbolConf.getTradeStep()).signum() == 0),
			I18nUtil.language("core.order_volumn_min_max_limit")
		);

		// 交易量限制查询仍依赖数据库，后续可通过账户交易量缓存优化
		BigDecimal totalVolume;
		try (var timer = new SlowTradeStep("account.totalTradeValue", symbol.getSymbol())) {
			totalVolume = accountService.totalTradeValue(account.getId(), orderCreate.getSymbol());
		}

		totalVolume = totalVolume.add(orderCreate.getOrderVolume());
		//交易量限制
		Assert.isTrue(symbolConf.getTradeLimit().signum() == 0 || totalVolume.compareTo(symbolConf.getTradeLimit()) <= 0, I18nUtil.language("core.account_trade_volumn_limit"));
		// 名义价值限制
		BigDecimal totalNominal = tradeService.tradeAmount(symbolConf.getContractSize(), priceJson.getBigDecimal("sell"), totalVolume, symbolConf.getProfitCurrency());
		Assert.isTrue(totalNominal.compareTo(symbolConf.getNominalValue()) <= 0, I18nUtil.language("core.max_nominal_limit"));

		// 浮动杠杆，手数/名义价值 限制杠杆倍数
		JSONObject prepaymentConf = JSON.parseObject(symbolConf.getPrepaymentConf());
		if (prepaymentConf.getString("mode").equals("float_leverage")) {
			BigDecimal leverageMultiple = new BigDecimal(orderCreate.getLeverageMultiple());
			JSONObject floatLeverage = prepaymentConf.getJSONObject(prepaymentConf.getString("mode"));
			Assert.isTrue(leverageMultiple.compareTo(floatLeverage.getBigDecimal("max_lever")) <= 0
					&& leverageMultiple.compareTo(floatLeverage.getBigDecimal("min_lever")) >= 0,
				I18nUtil.language("core.float_lever_multiple_min_max_limit"));
			floatLeverGrade(floatLeverage, totalVolume, totalNominal, leverageMultiple);
		}
	}

	/**
	 * 判断交易时间和假期
	 * @param orderType
	 * @param orderCreateReason
	 * @param symbol
	 * @param symbolConf
	 */
	@Override
	public void tradeTimeValidate(OrderType orderType, OrderCreateReason orderCreateReason, String symbol, SymbolConfEntity symbolConf) {
		// 除强制平仓、止盈止损单创建，其他订单均要判断交易时间和假期
		if(orderType != OrderType.TAKE_PROFIT_ORDER && orderType != OrderType.STOP_LOSS_ORDER
			&& orderCreateReason != OrderCreateReason.STOP_OUT) {
			// 判断是否假期
			Boolean isHoliday;
			try (var timer = new SlowTradeStep("holiday.symbolIsHoliday", symbol)) {
				isHoliday = holidayService.symbolIsHoliday(symbol);
			}
			Assert.isTrue(isHoliday, I18nUtil.language("core.holiday_not_create_order"));
			// 判断交易时间
			Assert.isTrue(TradeValidateUtils.tradingTimeValidate(JSON.parseObject(symbolConf.getTradeTimeConf())), I18nUtil.language("core.current_not_trade_time"));
		}
	}

	/**
	 * 止盈止损限价和停损级别校验
	 * @param tradeDirection
	 * @param stopLoss
	 * @param takeProfit
	 * @param contrastPrice
	 * @param limitStopLevel
	 */
	@Override
	public void stopValidate(TradeDirection tradeDirection, BigDecimal stopLoss, BigDecimal takeProfit, BigDecimal contrastPrice, BigDecimal limitStopLevel) {
		// 止盈止损校验
		if (stopLoss != null) {
			// 止损价格设置校验
			if (tradeDirection == TradeDirection.BUY) {
				// 止损价格【买】 <= 对比价格 - 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.subtract(limitStopLevel);
				Assert.isTrue(stopLoss.compareTo(contrastValue) <= 0, I18nUtil.language("core.stop_loss_price") + "<=" + contrastValue);
			} else if (tradeDirection == TradeDirection.SELL) {
				// 止损价格【卖】 >= 对比价格 + 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.add(limitStopLevel);
				Assert.isTrue(stopLoss.compareTo(contrastValue) >= 0, I18nUtil.language("core.stop_loss_price") + ">=" + contrastValue);
			}
		}
		if (takeProfit != null) {
			// 止盈价格设置校验
			if (tradeDirection == TradeDirection.BUY) {
				// 止盈价格【买】 >= 对比价格 + 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.add(limitStopLevel);
				Assert.isTrue(takeProfit.compareTo(contrastValue) >= 0, I18nUtil.language("core.take_profit_price") + ">=" + contrastValue);
			} else if (tradeDirection == TradeDirection.SELL) {
				// 止盈价格【卖】 <= 对比价格 - 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.subtract(limitStopLevel);
				Assert.isTrue(takeProfit.compareTo(contrastValue) <= 0, I18nUtil.language("core.take_profit_price") + "<=" + contrastValue);
			}
		}
	}

	/**
	 * 限价设置校验
	 * @param orderType
	 * @param limitPrice
	 * @param contrastPrice
	 * @param limitStopLevel
	 * @param symbolDecimal
	 * @return
	 */
	@Override
	public BigDecimal limitValidate(OrderType orderType, BigDecimal limitPrice, BigDecimal contrastPrice, BigDecimal limitStopLevel, Integer symbolDecimal) {
		// 限价校验
		BigDecimal limitContrastPrice = BigDecimal.ZERO;
		if (orderType == OrderType.LIMIT_BUY_ORDER || orderType == OrderType.LIMIT_SELL_ORDER ||
			orderType == OrderType.STOP_LOSS_LIMIT_BUY_ORDER || orderType == OrderType.STOP_LOSS_LIMIT_SELL_ORDER ||
			orderType == OrderType.STOP_LOSS_MARKET_BUY_ORDER || orderType == OrderType.STOP_LOSS_MARKET_SELL_ORDER) {
			// 限价价格设置校验
			if (orderType == OrderType.LIMIT_BUY_ORDER || orderType == OrderType.STOP_LOSS_LIMIT_SELL_ORDER || orderType == OrderType.STOP_LOSS_MARKET_SELL_ORDER) {
				// 限价价格【买】 & 停损限价价格【卖】 & 停损市价价格【卖】 <= 当前价格 - 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.subtract(limitStopLevel);
				Assert.isTrue(limitPrice.compareTo(contrastValue) <= 0, I18nUtil.language("core.limit_price") + "<=" + contrastValue.setScale(symbolDecimal, BigDecimal.ROUND_DOWN));
			} else if (orderType == OrderType.LIMIT_SELL_ORDER || orderType == OrderType.STOP_LOSS_LIMIT_BUY_ORDER || orderType == OrderType.STOP_LOSS_MARKET_BUY_ORDER) {
				// 限价价格【卖】 & 停损限价价格【买】 & 停损市价价格【买】 >= 当前价格 + 限价和停损级别 * 品种小数位(例：0.01)
				BigDecimal contrastValue = contrastPrice.add(limitStopLevel);
				Assert.isTrue(limitPrice.compareTo(contrastValue) >= 0, I18nUtil.language("core.limit_price") + ">=" + contrastValue.setScale(symbolDecimal, BigDecimal.ROUND_DOWN));
			}
			limitContrastPrice = limitPrice;
		}
		return limitContrastPrice;
	}

	/**
	 * 验证止盈单、止损单限制
	 * @param orderTypeConf
	 * @param stopLoss
	 * @param takeProfit
	 * @return
	 */
	@Override
	public List<String> validateStopLimit(String orderTypeConf, BigDecimal stopLoss, BigDecimal takeProfit) {
		// 验证订单类型与配置限制订单类型
		String[] orderTypeArray = orderTypeConf.split(",");
		List<String> orderTypeList = Arrays.asList(orderTypeArray);
		boolean stopLossOrder = orderTypeList.contains(OrderType.STOP_LOSS_ORDER.getCode());			// 止损单
		Assert.isTrue(stopLossOrder || (!stopLossOrder && stopLoss==null), I18nUtil.language("core.account_not_create_type_order"));
		boolean takeProfitOrder = orderTypeList.contains(OrderType.TAKE_PROFIT_ORDER.getCode());		// 止盈单
		Assert.isTrue(takeProfitOrder || (!takeProfitOrder && takeProfit==null), I18nUtil.language("core.account_not_create_type_order"));
		return orderTypeList;
	}

	/**
	 * 匹配浮动杠杆等级限制
	 * @param floatLeverage
	 * @param totalVolume
	 * @param totalNominal
	 * @param leverageMultiple
	 * @return
	 */
	@Override
	public void floatLeverGrade(JSONObject floatLeverage, BigDecimal totalVolume, BigDecimal totalNominal, BigDecimal leverageMultiple) {
		String leverType = floatLeverage.getString("type");
		JSONArray leverGrade = floatLeverage.getJSONArray("lever_grade");
		if (leverGrade !=null) {
			for (int i = 0; i < leverGrade.size(); i ++) {
				JSONObject grade = leverGrade.getJSONObject(i);
				if (grade.getBigDecimal("lever_start_value").compareTo(leverageMultiple) <= 0
					&& grade.getBigDecimal("lever_end_value").compareTo(leverageMultiple) >= 0) {
					if (leverType.equals("volume") && totalVolume.compareTo(grade.getBigDecimal("bag_nominal_value")) <= 0) break;	// 按手数限制
					else if (leverType.equals("nominal") && totalNominal.compareTo(grade.getBigDecimal("bag_nominal_value")) <= 0) break;	// 按名义价值限制
				}
				Assert.isTrue(i < leverGrade.size()-1, I18nUtil.language("core.float_lever_multiple_conf_fail"));
			}
			Assert.isTrue(leverGrade.size() != 0, I18nUtil.language("core.float_lever_multiple_conf_fail"));
		}
	}

}
