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
import org.trade.payment.dto.ChannelConfigSearchDTO;
import org.trade.payment.entity.ChannelConfigEntity;

import java.util.Objects;

/**
 * 渠道管理配置表 包装类,返回视图层所需的字段
 *
 * @author sam
 * @since 2024-12-10
 */
public class ChannelConfigWrapper extends BaseEntityWrapper<ChannelConfigEntity, ChannelConfigSearchDTO>  {

	public static ChannelConfigWrapper build() {
		return new ChannelConfigWrapper();
 	}

	@Override
	public ChannelConfigSearchDTO entityVO(ChannelConfigEntity channelConfig) {
		ChannelConfigSearchDTO channelConfigSearchDTO = Objects.requireNonNull(BeanUtil.copy(channelConfig, ChannelConfigSearchDTO.class));

		//User createUser = UserCache.getUser(channelConfig.getCreateUser());
		//User updateUser = UserCache.getUser(channelConfig.getUpdateUser());
		//channelConfigVO.setCreateUserName(createUser.getName());
		//channelConfigVO.setUpdateUserName(updateUser.getName());

		return channelConfigSearchDTO;
	}


}
