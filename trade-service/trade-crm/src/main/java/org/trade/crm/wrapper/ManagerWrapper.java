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
package org.trade.crm.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.crm.entity.ManagerEntity;
import org.trade.crm.vo.ManagerVO;
import java.util.Objects;

/**
 * 经理用户 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-05-19
 */
public class ManagerWrapper extends BaseEntityWrapper<ManagerEntity, ManagerVO>  {

	public static ManagerWrapper build() {
		return new ManagerWrapper();
 	}

	@Override
	public ManagerVO entityVO(ManagerEntity manager) {
		ManagerVO managerVO = Objects.requireNonNull(BeanUtil.copy(manager, ManagerVO.class));

		//User createUser = UserCache.getUser(manager.getCreateUser());
		//User updateUser = UserCache.getUser(manager.getUpdateUser());
		//managerVO.setCreateUserName(createUser.getName());
		//managerVO.setUpdateUserName(updateUser.getName());

		return managerVO;
	}


}
