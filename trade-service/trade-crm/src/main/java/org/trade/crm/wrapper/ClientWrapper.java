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
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.vo.ClientVO;
import java.util.Objects;

/**
 * 客户 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-05-20
 */
public class ClientWrapper extends BaseEntityWrapper<ClientEntity, ClientVO>  {

	public static ClientWrapper build() {
		return new ClientWrapper();
 	}

	@Override
	public ClientVO entityVO(ClientEntity client) {
		ClientVO clientVO = Objects.requireNonNull(BeanUtil.copy(client, ClientVO.class));

		//User createUser = UserCache.getUser(client.getCreateUser());
		//User updateUser = UserCache.getUser(client.getUpdateUser());
		//clientVO.setCreateUserName(createUser.getName());
		//clientVO.setUpdateUserName(updateUser.getName());

		return clientVO;
	}


}
