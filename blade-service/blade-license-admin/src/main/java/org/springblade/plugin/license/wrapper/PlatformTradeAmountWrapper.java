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
package org.springblade.plugin.license.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.plugin.license.entity.PlatformTradeAmountEntity;
import org.springblade.plugin.license.vo.PlatformTradeAmountVO;
import java.util.Objects;

/**
 * 平台交易额记录 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-02-28
 */
public class PlatformTradeAmountWrapper extends BaseEntityWrapper<PlatformTradeAmountEntity, PlatformTradeAmountVO>  {

	public static PlatformTradeAmountWrapper build() {
		return new PlatformTradeAmountWrapper();
 	}

	@Override
	public PlatformTradeAmountVO entityVO(PlatformTradeAmountEntity platformTradeAmount) {
		PlatformTradeAmountVO platformTradeAmountVO = Objects.requireNonNull(BeanUtil.copy(platformTradeAmount, PlatformTradeAmountVO.class));

		//User createUser = UserCache.getUser(platformTradeAmount.getCreateUser());
		//User updateUser = UserCache.getUser(platformTradeAmount.getUpdateUser());
		//platformTradeAmountVO.setCreateUserName(createUser.getName());
		//platformTradeAmountVO.setUpdateUserName(updateUser.getName());

		return platformTradeAmountVO;
	}


}
