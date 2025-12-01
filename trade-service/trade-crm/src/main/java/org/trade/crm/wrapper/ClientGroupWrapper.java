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
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.vo.ClientGroupVO;
import java.util.Objects;

/**
 * 客户用户组 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-05-20
 */
public class ClientGroupWrapper extends BaseEntityWrapper<ClientGroupEntity, ClientGroupVO>  {

	public static ClientGroupWrapper build() {
		return new ClientGroupWrapper();
 	}

	@Override
	public ClientGroupVO entityVO(ClientGroupEntity clientGroup) {
		ClientGroupVO clientGroupVO = Objects.requireNonNull(BeanUtil.copy(clientGroup, ClientGroupVO.class));

		//User createUser = UserCache.getUser(clientGroup.getCreateUser());
		//User updateUser = UserCache.getUser(clientGroup.getUpdateUser());
		//clientGroupVO.setCreateUserName(createUser.getName());
		//clientGroupVO.setUpdateUserName(updateUser.getName());

		return clientGroupVO;
	}


}
