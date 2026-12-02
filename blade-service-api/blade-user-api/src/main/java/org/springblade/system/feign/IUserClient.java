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
package org.springblade.system.feign;


import org.springblade.core.launch.constant.AppConstant;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.entity.UserOauth;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * User Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = AppConstant.APPLICATION_SYSTEM_NAME
)
public interface IUserClient {

	String API_PREFIX = "/client";
	String USER_INFO = API_PREFIX + "/user-info";
	String USER_INFO_BY_TYPE = API_PREFIX + "/user-info-by-type";
	String USER_INFO_BY_ID = API_PREFIX + "/user-info-by-id";
	String USER_INFO_BY_IDLIST = API_PREFIX + "/user-info-by-idlist";
	String USER_INFO_BY_ACCOUNT = API_PREFIX + "/user-info-by-account";

	String USER_LIST_BY_TYPE = API_PREFIX + "/user-list-by-type";
	String USER_AUTH_INFO = API_PREFIX + "/user-auth-info";
	String SAVE_USER = API_PREFIX + "/save-user";
	String SAVE_USER_RETURN = API_PREFIX + "/save-user-return";
	String UPDATE_USER = API_PREFIX + "/update-user";
	String UPDATE_USER_INFO = API_PREFIX + "/update-user-info";
	String EDIT_PASSWORD = API_PREFIX + "/edit-password";
	String VALIDATE_PASSWORD = API_PREFIX + "/validate-password";
	String REMOVE_USER = API_PREFIX + "/remove-user";
	String UPDATE_USER_LOGIN = API_PREFIX + "/update-user-login";

	String USER_LIST_BY_CLIENT_GROUP= API_PREFIX+"userListByClientGroup";

	String USER_LIST_BY_UID= API_PREFIX+"userListByUid";

	String USER_LIST_BY_ACCOUNT_TYPE= API_PREFIX+"userListByAccountType";


	/**
	 * 获取用户信息
	 *
	 * @param userId 用户id
	 * @return
	 */
	@GetMapping(USER_INFO_BY_ID)
	R<User> userInfoById(@RequestParam("userId") Long userId);

	/**
	 * 获取用户信息
	 *
	 * @param userIdList 用户id集合
	 * @return
	 */
	@GetMapping(USER_INFO_BY_IDLIST)
	R<List<User>> userInfoByIdList(@RequestParam("userIdList") List<Long> userIdList);


	/**
	 * 根据账号获取用户信息
	 *
	 * @param tenantId 租户id
	 * @param account  账号
	 * @return
	 */
	@GetMapping(USER_INFO_BY_ACCOUNT)
	R<User> userByAccount(@RequestParam("tenantId") String tenantId, @RequestParam("account") String account);

	@GetMapping(USER_LIST_BY_TYPE)
	R<List<User>> userListByType(@RequestParam("userType") String userType);

	/**
	 * 获取用户信息
	 *
	 * @param tenantId 租户ID
	 * @param account  账号
	 * @return
	 */
	@GetMapping(USER_INFO)
	R<UserInfo> userInfo(@RequestParam("tenantId") String tenantId, @RequestParam("account") String account);

	/**
	 * 获取用户信息
	 *
	 * @param tenantId 租户ID
	 * @param account  账号
	 * @param userType 用户平台
	 * @return
	 */
	@GetMapping(USER_INFO_BY_TYPE)
	R<UserInfo> userInfo(@RequestParam("tenantId") String tenantId, @RequestParam("account") String account, @RequestParam("userType") String userType);

	/**
	 * 获取第三方平台信息
	 *
	 * @param userOauth 第三方授权用户信息
	 * @return UserInfo
	 */
	@PostMapping(USER_AUTH_INFO)
	R<UserInfo> userAuthInfo(@RequestBody UserOauth userOauth);

	/**
	 * 新建用户
	 *
	 * @param user 用户实体
	 * @return
	 */
	@PostMapping(SAVE_USER)
	R<Boolean> saveUser(@RequestBody User user);

	/**
	 * 新建用户返回ID
	 *
	 * @param user 用户实体
	 * @return
	 */
	@PostMapping(SAVE_USER_RETURN)
	R<Long> saveUserReturnId(@RequestBody User user);

	/**
	 * 修改用户
	 *
	 * @param user 用户实体
	 * @return
	 */
	@PostMapping(UPDATE_USER)
	R<Boolean> updateUser(@RequestBody User user);

	/**
	 * 修改用户基本信息
	 *
	 * @param user 用户实体
	 * @return
	 */
	@PostMapping(UPDATE_USER_INFO)
	R<Boolean> updateUserInfo(@RequestBody User user);

	/**
	 * 修改密码
	 * @param passwordSubmitVO
	 * @return
	 */
	@PostMapping(EDIT_PASSWORD)
	R<Boolean> editPassword(@RequestBody PasswordSubmitVO passwordSubmitVO);

	/**
	 * 验证密码
	 * @param passwordSubmitVO
	 * @return
	 */
	@PostMapping(VALIDATE_PASSWORD)
	R<Boolean> validatePassword(@RequestBody PasswordSubmitVO passwordSubmitVO);

	/**
	 * 删除用户
	 *
	 * @param tenantIds 租户id集合
	 * @return
	 */
	@PostMapping(REMOVE_USER)
	R<Boolean> removeUser(@RequestParam("tenantIds") String tenantIds);

	/**
	 * 更新用户最后登录
	 * @param id
	 * @return
	 */
	@PostMapping(UPDATE_USER_LOGIN)
	R<Boolean> updateUserLogin(@RequestParam("id") Long id, @RequestParam("ip") String ip);


	@PostMapping(USER_LIST_BY_CLIENT_GROUP)
	R<List<User>> userListByClientGroup(@RequestParam("clientGroupIds") String clientGroupIds);

	@PostMapping(USER_LIST_BY_UID)
	R<List<User>> userListByUserUid(@RequestParam("userUid")String userUid);

	@PostMapping(USER_LIST_BY_ACCOUNT_TYPE)
	R<List<User>> userListByAccountType(@RequestParam("accountGroupId") String accountGroupId);
}
