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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dreamlu.mica.ip2region.core.Ip2regionSearcher;
import net.dreamlu.mica.ip2region.core.IpInfo;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DigestUtil;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.entity.UserOauth;
import org.springblade.system.enums.UserEnum;
import org.springblade.system.service.IUserService;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务Feign实现类
 *
 * @author Chill
 */
@NonDS
@ApiIgnore
@RestController
@AllArgsConstructor
@Slf4j
public class UserClient implements IUserClient {

	private final IUserService service;
	private final Ip2regionSearcher ip2regionSearcher;

	@Override
	@GetMapping(USER_INFO_BY_ID)
	public R<User> userInfoById(Long userId) {
		return R.data(service.getById(userId));
	}

	@Override
	@GetMapping(USER_INFO_BY_IDLIST)
	public R<List<User>> userInfoByIdList(List<Long> userIdList) {
		return R.data(service.UserInfoByIdList(userIdList));
	}

	@Override
	@GetMapping(USER_INFO_BY_ACCOUNT)
	public R<User> userByAccount(String tenantId, String account) {
		return R.data(service.userByAccount(tenantId, account));
	}

	@Override
	public R<List<User>> userListByType(String userType) {
		return R.data(service.userListByType(userType));
	}

	@Override
	@GetMapping(USER_INFO)
	public R<UserInfo> userInfo(String tenantId, String account) {
		return R.data(service.userInfo(tenantId, account));
	}

	@Override
	@GetMapping(USER_INFO_BY_TYPE)
	public R<UserInfo> userInfo(String tenantId, String account, String userType) {
		return R.data(service.userInfo(tenantId, account, UserEnum.of(userType)));
	}

	@Override
	@PostMapping(USER_AUTH_INFO)
	public R<UserInfo> userAuthInfo(@RequestBody UserOauth userOauth) {
		return R.data(service.userInfo(userOauth));
	}

	@Override
	@PostMapping(SAVE_USER)
	public R<Boolean> saveUser(@RequestBody User user) {
		return R.data(service.submit(user));
	}

	@Override
	@PostMapping(SAVE_USER_RETURN)
	public R<Long> saveUserReturnId(User user) {
		boolean submit = service.submit(user);
		Assert.isTrue(submit, "保存失败");
		return R.data(user.getId());
	}

	@Override
	@PostMapping(UPDATE_USER)
	public R<Boolean> updateUser(User user) {
		return R.data(service.updateUser(user));
	}

	@Override
	@PostMapping(UPDATE_USER_INFO)
	public R<Boolean> updateUserInfo(User user) {
		return R.data(service.updateUserInfo(user));
	}

	@Override
	@PostMapping(EDIT_PASSWORD)
	public R<Boolean> editPassword(PasswordSubmitVO passwordSubmitVO) {
		boolean update = service.update(Wrappers.<User>update().lambda()
			.set(User::getPassword, DigestUtil.hex(passwordSubmitVO.getPassword())).eq(User::getId, passwordSubmitVO.getUserId()));
		return R.data(update);
	}

	@Override
	@PostMapping(VALIDATE_PASSWORD)
	public R<Boolean> validatePassword(PasswordSubmitVO passwordSubmitVO) {
		log.info("修改密码入参={}", JSON.toJSON(passwordSubmitVO));
		User user = service.getById(passwordSubmitVO.getUserId());
		boolean validate = user.getPassword().equals(DigestUtil.hex(passwordSubmitVO.getPassword()));
		log.info("修改密码结果={}", JSON.toJSON(validate));
		return R.data(validate);
	}

	@Override
	@PostMapping(REMOVE_USER)
	public R<Boolean> removeUser(String ids) {
		return R.data(service.removeUser(ids));
	}

	@Override
	@PostMapping(UPDATE_USER_LOGIN)
	public R<Boolean> updateUserLogin(@RequestParam("id") Long id, @RequestParam("ip") String ip) {
		IpInfo ipInfo = ip2regionSearcher.memorySearch(ip);

		User user = new User();
		user.setId(id);
		user.setLastLoginTime(LocalDateTime.now());
		user.setLastLoginIp(ip);
		user.setLastLoginAddress(ipInfo.getAddressAndIsp());
		return R.status(service.updateById(user));
	}

	@Override
	@PostMapping(USER_LIST_BY_CLIENT_GROUP)
	public R<List<User>> userListByClientGroup(String clientGroupIds) {
		return R.data(service.userListByClientGroup(clientGroupIds));
	}

	@Override
	@PostMapping(USER_LIST_BY_UID)
	public R<List<User>> userListByUserUid(String userUid) {
		return R.data(service.userListByUid(userUid));
	}

	@Override
	@PostMapping(USER_LIST_BY_ACCOUNT_TYPE)
	public R<List<User>> userListByAccountType(String accountGroupId) {
		return  R.data(service.userListByAccountType(accountGroupId));
	}

}
