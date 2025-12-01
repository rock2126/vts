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
import org.trade.payment.entity.ExchangeRateLogEntity;
import org.trade.payment.vo.ExchangeRateLogVO;
import java.util.Objects;

/**
 * 汇率日志表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2024-12-12
 */
public class ExchangeRateLogWrapper extends BaseEntityWrapper<ExchangeRateLogEntity, ExchangeRateLogVO>  {

	public static ExchangeRateLogWrapper build() {
		return new ExchangeRateLogWrapper();
 	}

	@Override
	public ExchangeRateLogVO entityVO(ExchangeRateLogEntity exchangeRateLog) {
		ExchangeRateLogVO exchangeRateLogVO = Objects.requireNonNull(BeanUtil.copy(exchangeRateLog, ExchangeRateLogVO.class));

		//User createUser = UserCache.getUser(exchangeRateLog.getCreateUser());
		//User updateUser = UserCache.getUser(exchangeRateLog.getUpdateUser());
		//exchangeRateLogVO.setCreateUserName(createUser.getName());
		//exchangeRateLogVO.setUpdateUserName(updateUser.getName());

		return exchangeRateLogVO;
	}


}
