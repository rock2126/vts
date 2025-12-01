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
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.vo.LeadVO;
import java.util.Objects;

/**
 * 带单人 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2024-07-15
 */
public class LeadWrapper extends BaseEntityWrapper<LeadEntity, LeadVO>  {

	public static LeadWrapper build() {
		return new LeadWrapper();
 	}

	@Override
	public LeadVO entityVO(LeadEntity lead) {
		LeadVO leadVO = Objects.requireNonNull(BeanUtil.copy(lead, LeadVO.class));

		//User createUser = UserCache.getUser(lead.getCreateUser());
		//User updateUser = UserCache.getUser(lead.getUpdateUser());
		//leadVO.setCreateUserName(createUser.getName());
		//leadVO.setUpdateUserName(updateUser.getName());

		return leadVO;
	}


}
