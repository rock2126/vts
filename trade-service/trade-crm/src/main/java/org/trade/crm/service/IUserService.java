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
package org.trade.crm.service;

import org.springblade.system.entity.User;

/**
 * 用户 服务类
 *
 * @author trade
 * @since 2024-05-20
 */
public interface IUserService {

	/**
	 * 修改用户密码
	 * @param clientId
	 * @param newPassword
	 * @return
	 */
	Boolean editPwd(Long clientId, String newPassword);

	/**
	 * 修改用户密码
	 * @param user
	 * @param newPassword
	 * @return
	 */
	Boolean editPwd(User user, String newPassword);

    void checkPhoneValidateCode(Integer inputValidateCode,Integer redisValidateCode);

	void checkEmailValidateCode(Integer inputValidateCode,Integer redisValidateCode);
}
