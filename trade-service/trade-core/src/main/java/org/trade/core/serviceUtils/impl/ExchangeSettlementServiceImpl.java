/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.serviceUtils.IExchangeSettlementService;
import org.trade.core.service.ISymbolsService;

import java.math.BigDecimal;

/**
 * 结汇记录表 服务实现类
 *
 * @author trade
 * @since 2024-08-08
 */
@Service
public class ExchangeSettlementServiceImpl implements IExchangeSettlementService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private ISymbolsService symbolsService;

	/**
	 * 结汇 其他币种 > USD
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @param symbolExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal exchangeSettlementUsd(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency, String symbolExchangeRate) {
		// 结汇
		BigDecimal exchangeRate = null;
		if (symbolExchangeRate == null) {
			SymbolsEntity symbol = getSymbol(exchangeCurrency, settlementCurrency);
			exchangeCurrency = symbol.getSymbol().substring(0, 3);
			settlementCurrency = symbol.getSymbol().substring(3, 6);
			exchangeRate = getExchangeRate(symbol.getSymbol());
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		} else {
			String[] split = symbolExchangeRate.split(",");
			String symbolExchange = split[0];
			exchangeRate = new BigDecimal(split[1]);
			exchangeCurrency = symbolExchange.substring(0, 3);
			settlementCurrency = symbolExchange.substring(3, 6);
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		}
		// TODO 账户货币默认USD
		BigDecimal settlementMoney = settlementMoney(exchangeMoney, exchangeRate, settlementCurrency.equalsIgnoreCase("USD"));
		return settlementMoney;
	}

	/**
	 * 结汇 USD > 其他币种
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @return
	 */
	@Override
	public BigDecimal usdExchangeSettlement(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency, String symbolExchangeRate) {
		// 结汇
		BigDecimal exchangeRate = null;
		if (symbolExchangeRate == null) {
			SymbolsEntity symbol = getSymbol(exchangeCurrency, settlementCurrency);
			exchangeCurrency = symbol.getSymbol().substring(0, 3);
			settlementCurrency = symbol.getSymbol().substring(3, 6);
			exchangeRate = getExchangeRate(symbol.getSymbol());
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		} else {
			String[] split = symbolExchangeRate.split(",");
			String symbolExchange = split[0];
			exchangeRate = new BigDecimal(split[1]);
			exchangeCurrency = symbolExchange.substring(0, 3);
			settlementCurrency = symbolExchange.substring(3, 6);
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		}
		// TODO 账户货币默认USD
		BigDecimal settlementMoney = settlementMoney(exchangeMoney, exchangeRate, exchangeCurrency.equalsIgnoreCase("USD"));
		return settlementMoney;
	}

	/**
	 * 查询结汇产品
	 * @param exchangeCurrency
	 * @param settlementCurrency
	 * @return
	 */
	private SymbolsEntity getSymbol(String exchangeCurrency, String settlementCurrency) {
		// 查询结汇产品
		SymbolsEntity symbol = symbolsService.getSymbol(exchangeCurrency + settlementCurrency);
		if (symbol == null) symbol = symbolsService.getSymbol(settlementCurrency + exchangeCurrency);
		Assert.notNull(symbol, I18nUtil.language("validate.not_null", "symbol"));
		return symbol;
	}

	/**
	 * 查询汇率
	 * @param symbol
	 * @return
	 */
	private BigDecimal getExchangeRate(String symbol) {
		// 获取产品行情
		Object priceObj = bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, symbol);
		Assert.notNull(priceObj, I18nUtil.language("validate.get_price_failed"));
		JSONObject priceJson = JSON.parseObject(priceObj.toString());
		JSONObject priceData = priceJson.getJSONObject("priceData");
		BigDecimal exchangeRate = priceData.getBigDecimal("sell");
		return exchangeRate;
	}

	/**
	 * 计算结汇金额
	 * @param exchangeMoney
	 * @param exchangeRate
	 * @param isMultiply
	 * @return
	 */
	private BigDecimal settlementMoney(BigDecimal exchangeMoney, BigDecimal exchangeRate, Boolean isMultiply) {
		// 计算结汇金额, 【USD > 其他币种】 品种USD在后，用除法, 品种USD在前，用乘法。 【其他币种 > USD】 品种USD在前，用除法, 品种USD在后，用乘法
		BigDecimal settlementMoney = BigDecimal.ZERO;
		if (isMultiply) {
			settlementMoney = exchangeMoney.multiply(exchangeRate);
		} else {
			settlementMoney = exchangeMoney.divide(exchangeRate, 8, BigDecimal.ROUND_DOWN);
		}

		return settlementMoney;
	}

}
