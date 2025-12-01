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
package org.trade.agent.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.agent.entity.SettingsEntity;
import org.trade.agent.vo.SettingsVO;
import java.util.Objects;

/**
 * 代理商设置表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-09
 */
public class SettingsWrapper extends BaseEntityWrapper<SettingsEntity, SettingsVO>  {

	public static SettingsWrapper build() {
		return new SettingsWrapper();
 	}

	@Override
	public SettingsVO entityVO(SettingsEntity settings) {
		SettingsVO settingsVO = Objects.requireNonNull(BeanUtil.copy(settings, SettingsVO.class));

		//User createUser = UserCache.getUser(settings.getCreateUser());
		//User updateUser = UserCache.getUser(settings.getUpdateUser());
		//settingsVO.setCreateUserName(createUser.getName());
		//settingsVO.setUpdateUserName(updateUser.getName());

		return settingsVO;
	}


}
