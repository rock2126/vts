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
package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.feign.ISymbolsClient;
import org.trade.listener.service.IExchangeSettlementService;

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

	private static final String DEFAULT_CURRENCY = "USD";

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private ISymbolsClient symbolsClient;

	/**
	 * 结汇
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @return
	 */
	@Override
	public BigDecimal exchangeSettlement(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency) {
		String sourceCurrency = normalizeCurrency(exchangeCurrency);
		String targetCurrency = normalizeCurrency(settlementCurrency);
		if (sourceCurrency.equalsIgnoreCase(targetCurrency)) return exchangeMoney;
		BigDecimal exchangeRate = BigDecimal.ZERO;

		// 查询结汇产品
		SymbolsEntity symbol = null;
		R<SymbolsEntity> symbolR1 = symbolsClient.getSymbol(sourceCurrency + targetCurrency);
		if (symbolR1 != null && symbolR1.isSuccess() && symbolR1.getData() != null && symbolR1.getData().getSymbol() != null) symbol = symbolR1.getData();
		if (symbol == null) {
			R<SymbolsEntity> symbolR2 = symbolsClient.getSymbol(targetCurrency + sourceCurrency);
			if (symbolR2 != null && symbolR2.isSuccess() && symbolR2.getData() != null && symbolR2.getData().getSymbol() != null) symbol = symbolR2.getData();
		}
		if (symbol == null) throw new IllegalArgumentException(I18nUtil.language("validate.not_null", "exchangeSymbols"));

		// 获取产品行情（按对应汇率交易品种查询）
		Object priceObj = bladeRedis.getHashOps().get(RedisKey.MARKET_LATEST_PRICE, symbol.getSymbol());
		if (priceObj == null) throw new IllegalArgumentException(I18nUtil.language("validate.not_market_price_null"));
		JSONObject priceJson = JSON.parseObject(priceObj.toString());
		JSONObject priceData = priceJson.getJSONObject("priceData");
		exchangeRate = priceData.getBigDecimal("sell");
		if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException(I18nUtil.language("validate.not_null", "exchangeRate"));
		}

		// 计算结汇金额
		BigDecimal settlementMoney = BigDecimal.ZERO;
		if ((sourceCurrency + targetCurrency).equalsIgnoreCase(symbol.getSymbol()))
			settlementMoney = exchangeMoney.multiply(exchangeRate);
		else
			settlementMoney = exchangeMoney.divide(exchangeRate, 8, RoundingMode.DOWN);

		return settlementMoney;
	}

	private static String normalizeCurrency(String currency) {
		if (currency == null || currency.trim().isEmpty()) {
			return DEFAULT_CURRENCY;
		}
		return currency.trim().toUpperCase(Locale.ROOT);
	}

}
