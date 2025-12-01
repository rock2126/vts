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
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.vo.CommissionRecordsVO;
import java.util.Objects;

/**
 * 代理商返佣记录表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-09
 */
public class CommissionRecordsWrapper extends BaseEntityWrapper<CommissionRecordsEntity, CommissionRecordsVO>  {

	public static CommissionRecordsWrapper build() {
		return new CommissionRecordsWrapper();
 	}

	@Override
	public CommissionRecordsVO entityVO(CommissionRecordsEntity commissionRecords) {
		CommissionRecordsVO commissionRecordsVO = Objects.requireNonNull(BeanUtil.copy(commissionRecords, CommissionRecordsVO.class));

		//User createUser = UserCache.getUser(commissionRecords.getCreateUser());
		//User updateUser = UserCache.getUser(commissionRecords.getUpdateUser());
		//commissionRecordsVO.setCreateUserName(createUser.getName());
		//commissionRecordsVO.setUpdateUserName(updateUser.getName());

		return commissionRecordsVO;
	}


}
