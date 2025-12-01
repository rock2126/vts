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
package org.trade.core.serviceUtils;

import java.math.BigDecimal;

/**
 * 结汇记录表 服务类
 *
 * @author trade
 * @since 2024-08-08
 */
public interface IExchangeSettlementService {

	/**
	 * 结汇 其他币种 > USD
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @param symbolExchangeRate 汇率
	 * @return
	 */
	BigDecimal exchangeSettlementUsd(String exchangeCurrency, BigDecimal exchangeMoney,String settlementCurrency, String symbolExchangeRate);

	/**
	 * 结汇 USD > 其他币种
	 * @param exchangeCurrency
	 * @param exchangeMoney
	 * @param settlementCurrency
	 * @return
	 */
	BigDecimal usdExchangeSettlement(String exchangeCurrency, BigDecimal exchangeMoney, String settlementCurrency, String symbolExchangeRate);

}
