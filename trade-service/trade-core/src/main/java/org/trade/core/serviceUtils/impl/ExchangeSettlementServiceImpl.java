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
import java.math.RoundingMode;
import java.util.Locale;

/**
 * 结汇记录表 服务实现类
 *
 * @author trade
 * @since 2024-08-08
 */
@Service
public class ExchangeSettlementServiceImpl implements IExchangeSettlementService {

	public static final String DEFAULT_CURRENCY = "USD";

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private ISymbolsService symbolsService;

	/**
	 * 结汇 其他币种 > 账户结算币种（默认 USD）
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @param symbolExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal exchangeSettlementUsd(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency, String symbolExchangeRate) {
		String sourceCurrency = trimCurrency(exchangeCurrency);
		String targetCurrency = normalizeCurrency(settlementCurrency);
		if (sourceCurrency != null && sourceCurrency.equalsIgnoreCase(targetCurrency)) {
			return exchangeMoney;
		}
		// 结汇
		BigDecimal exchangeRate;
		String symbolExchange;
		if (symbolExchangeRate == null || symbolExchangeRate.trim().isEmpty()) {
			SymbolsEntity symbol = getSymbol(sourceCurrency != null ? sourceCurrency : DEFAULT_CURRENCY, targetCurrency);
			symbolExchange = symbol.getSymbol();
			exchangeRate = getExchangeRate(symbolExchange);
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		} else {
			String[] split = symbolExchangeRate.split(",");
			Assert.isTrue(split.length >= 2, I18nUtil.language("validate.not_null", "exchangeRate"));
			symbolExchange = split[0].trim();
			exchangeRate = new BigDecimal(split[1].trim());
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		}
		boolean isMultiply = isDirectQuoteForTarget(symbolExchange, sourceCurrency, targetCurrency);
		return settlementMoney(exchangeMoney, exchangeRate, isMultiply);
	}

	/**
	 * 结汇 账户结算币种（默认 USD） > 其他币种
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @return
	 */
	@Override
	public BigDecimal usdExchangeSettlement(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency, String symbolExchangeRate) {
		String sourceCurrency = normalizeCurrency(exchangeCurrency);
		String targetCurrency = trimCurrency(settlementCurrency);
		if (targetCurrency != null && sourceCurrency.equalsIgnoreCase(targetCurrency)) {
			return exchangeMoney;
		}
		// 结汇
		BigDecimal exchangeRate;
		String symbolExchange;
		if (symbolExchangeRate == null || symbolExchangeRate.trim().isEmpty()) {
			SymbolsEntity symbol = getSymbol(sourceCurrency, targetCurrency != null ? targetCurrency : DEFAULT_CURRENCY);
			symbolExchange = symbol.getSymbol();
			exchangeRate = getExchangeRate(symbolExchange);
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		} else {
			String[] split = symbolExchangeRate.split(",");
			Assert.isTrue(split.length >= 2, I18nUtil.language("validate.not_null", "exchangeRate"));
			symbolExchange = split[0].trim();
			exchangeRate = new BigDecimal(split[1].trim());
			Assert.notNull(exchangeRate, I18nUtil.language("validate.not_null", "exchangeRate"));
		}
		boolean isMultiply = isDirectQuoteForSource(symbolExchange, sourceCurrency, targetCurrency);
		return settlementMoney(exchangeMoney, exchangeRate, isMultiply);
	}

	private static String normalizeCurrency(String currency) {
		String trimmed = trimCurrency(currency);
		return trimmed != null ? trimmed : DEFAULT_CURRENCY;
	}

	private static String trimCurrency(String currency) {
		if (currency == null) {
			return null;
		}
		String trimmed = currency.trim();
		return trimmed.isEmpty() ? null : trimmed.toUpperCase(Locale.ROOT);
	}

	private static boolean isDirectQuoteForTarget(String symbolExchange, String sourceCurrency, String targetCurrency) {
		if (sourceCurrency != null) {
			if (symbolExchange.equalsIgnoreCase(sourceCurrency + targetCurrency)) {
				return true;
			}
			if (symbolExchange.equalsIgnoreCase(targetCurrency + sourceCurrency)) {
				return false;
			}
		}
		return symbolExchange.length() >= 6 && symbolExchange.substring(3, 6).equalsIgnoreCase(targetCurrency);
	}

	private static boolean isDirectQuoteForSource(String symbolExchange, String sourceCurrency, String targetCurrency) {
		if (targetCurrency != null) {
			if (symbolExchange.equalsIgnoreCase(sourceCurrency + targetCurrency)) {
				return true;
			}
			if (symbolExchange.equalsIgnoreCase(targetCurrency + sourceCurrency)) {
				return false;
			}
		}
		return symbolExchange.length() >= 3 && symbolExchange.substring(0, 3).equalsIgnoreCase(sourceCurrency);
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
		Assert.isTrue(exchangeRate != null && exchangeRate.compareTo(BigDecimal.ZERO) > 0, I18nUtil.language("validate.not_null", "exchangeRate"));
		// 计算结汇金额: 基准货币 -> 报价货币用乘法，报价货币 -> 基准货币用除法
		BigDecimal settlementMoney = BigDecimal.ZERO;
		if (isMultiply) {
			settlementMoney = exchangeMoney.multiply(exchangeRate);
		} else {
			settlementMoney = exchangeMoney.divide(exchangeRate, 8, RoundingMode.DOWN);
		}

		return settlementMoney;
	}

}
