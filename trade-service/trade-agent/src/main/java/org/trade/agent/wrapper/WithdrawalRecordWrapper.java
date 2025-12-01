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
import org.trade.agent.entity.WithdrawalRecordEntity;
import org.trade.agent.vo.WithdrawalRecordVO;
import java.util.Objects;

/**
 * 提现记录表 包装类,返回视图层所需的字段
 *
 * @author BladeX
 * @since 2025-04-09
 */
public class WithdrawalRecordWrapper extends BaseEntityWrapper<WithdrawalRecordEntity, WithdrawalRecordVO>  {

	public static WithdrawalRecordWrapper build() {
		return new WithdrawalRecordWrapper();
 	}

	@Override
	public WithdrawalRecordVO entityVO(WithdrawalRecordEntity withdrawalRecord) {
		WithdrawalRecordVO withdrawalRecordVO = Objects.requireNonNull(BeanUtil.copy(withdrawalRecord, WithdrawalRecordVO.class));

		//User createUser = UserCache.getUser(withdrawalRecord.getCreateUser());
		//User updateUser = UserCache.getUser(withdrawalRecord.getUpdateUser());
		//withdrawalRecordVO.setCreateUserName(createUser.getName());
		//withdrawalRecordVO.setUpdateUserName(updateUser.getName());

		return withdrawalRecordVO;
	}


}
