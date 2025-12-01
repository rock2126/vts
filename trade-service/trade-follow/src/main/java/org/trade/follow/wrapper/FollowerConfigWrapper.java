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
package org.trade.follow.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.follow.entity.FollowerConfigEntity;
import org.trade.follow.vo.FollowerConfigVO;
import java.util.Objects;

/**
 * 跟单用户配置 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2024-07-15
 */
public class FollowerConfigWrapper extends BaseEntityWrapper<FollowerConfigEntity, FollowerConfigVO>  {

	public static FollowerConfigWrapper build() {
		return new FollowerConfigWrapper();
 	}

	@Override
	public FollowerConfigVO entityVO(FollowerConfigEntity followerConfig) {
		FollowerConfigVO followerConfigVO = Objects.requireNonNull(BeanUtil.copy(followerConfig, FollowerConfigVO.class));

		//User createUser = UserCache.getUser(followerConfig.getCreateUser());
		//User updateUser = UserCache.getUser(followerConfig.getUpdateUser());
		//followerConfigVO.setCreateUserName(createUser.getName());
		//followerConfigVO.setUpdateUserName(updateUser.getName());

		return followerConfigVO;
	}


}
