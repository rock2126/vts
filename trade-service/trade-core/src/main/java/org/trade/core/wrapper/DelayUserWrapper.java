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
package org.trade.core.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.core.entity.DelayUserEntity;
import org.trade.core.vo.DelayUserVO;
import java.util.Objects;

/**
 * 交易延迟用户记录 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-02-10
 */
public class DelayUserWrapper extends BaseEntityWrapper<DelayUserEntity, DelayUserVO>  {

	public static DelayUserWrapper build() {
		return new DelayUserWrapper();
 	}

	@Override
	public DelayUserVO entityVO(DelayUserEntity delayUser) {
		DelayUserVO delayUserVO = Objects.requireNonNull(BeanUtil.copy(delayUser, DelayUserVO.class));

		//User createUser = UserCache.getUser(delayUser.getCreateUser());
		//User updateUser = UserCache.getUser(delayUser.getUpdateUser());
		//delayUserVO.setCreateUserName(createUser.getName());
		//delayUserVO.setUpdateUserName(updateUser.getName());

		return delayUserVO;
	}


}
