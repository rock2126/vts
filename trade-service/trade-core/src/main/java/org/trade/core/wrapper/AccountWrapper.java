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
import org.trade.core.entity.AccountEntity;
import org.trade.core.vo.AccountVO;
import java.util.Objects;

/**
 * 交易账户 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-04-24
 */
public class AccountWrapper extends BaseEntityWrapper<AccountEntity, AccountVO>  {

	public static AccountWrapper build() {
		return new AccountWrapper();
 	}

	@Override
	public AccountVO entityVO(AccountEntity account) {
		AccountVO accountVO = Objects.requireNonNull(BeanUtil.copy(account, AccountVO.class));

		//User createUser = UserCache.getUser(account.getCreateUser());
		//User updateUser = UserCache.getUser(account.getUpdateUser());
		//accountVO.setCreateUserName(createUser.getName());
		//accountVO.setUpdateUserName(updateUser.getName());

		return accountVO;
	}


}
