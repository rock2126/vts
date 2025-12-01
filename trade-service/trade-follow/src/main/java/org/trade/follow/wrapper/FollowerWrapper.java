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
import org.trade.follow.entity.FollowerEntity;
import org.trade.follow.vo.FollowerVO;
import java.util.Objects;

/**
 * 跟单人 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2024-07-15
 */
public class FollowerWrapper extends BaseEntityWrapper<FollowerEntity, FollowerVO>  {

	public static FollowerWrapper build() {
		return new FollowerWrapper();
 	}

	@Override
	public FollowerVO entityVO(FollowerEntity follower) {
		FollowerVO followerVO = Objects.requireNonNull(BeanUtil.copy(follower, FollowerVO.class));

		//User createUser = UserCache.getUser(follower.getCreateUser());
		//User updateUser = UserCache.getUser(follower.getUpdateUser());
		//followerVO.setCreateUserName(createUser.getName());
		//followerVO.setUpdateUserName(updateUser.getName());

		return followerVO;
	}


}
