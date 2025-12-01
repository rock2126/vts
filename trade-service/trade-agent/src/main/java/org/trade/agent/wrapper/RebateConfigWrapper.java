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
import org.trade.agent.entity.RebateConfigEntity;
import org.trade.agent.vo.RebateConfigVO;
import java.util.Objects;

/**
 * 代理商返佣配置表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-09
 */
public class RebateConfigWrapper extends BaseEntityWrapper<RebateConfigEntity, RebateConfigVO>  {

	public static RebateConfigWrapper build() {
		return new RebateConfigWrapper();
 	}

	@Override
	public RebateConfigVO entityVO(RebateConfigEntity rebateConfig) {
		RebateConfigVO rebateConfigVO = Objects.requireNonNull(BeanUtil.copy(rebateConfig, RebateConfigVO.class));

		//User createUser = UserCache.getUser(rebateConfig.getCreateUser());
		//User updateUser = UserCache.getUser(rebateConfig.getUpdateUser());
		//rebateConfigVO.setCreateUserName(createUser.getName());
		//rebateConfigVO.setUpdateUserName(updateUser.getName());

		return rebateConfigVO;
	}


}
