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
package org.trade.payment.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.vo.ExchangeRateVO;
import java.util.Objects;

/**
 * 汇率管理表 包装类,返回视图层所需的字段
 *
 * @author sam
 * @since 2024-12-12
 */
public class ExchangeRateWrapper extends BaseEntityWrapper<ExchangeRateEntity, ExchangeRateVO>  {

	public static ExchangeRateWrapper build() {
		return new ExchangeRateWrapper();
 	}

	@Override
	public ExchangeRateVO entityVO(ExchangeRateEntity exchangeRate) {
		ExchangeRateVO exchangeRateVO = Objects.requireNonNull(BeanUtil.copy(exchangeRate, ExchangeRateVO.class));

		//User createUser = UserCache.getUser(exchangeRate.getCreateUser());
		//User updateUser = UserCache.getUser(exchangeRate.getUpdateUser());
		//exchangeRateVO.setCreateUserName(createUser.getName());
		//exchangeRateVO.setUpdateUserName(updateUser.getName());

		return exchangeRateVO;
	}


}
