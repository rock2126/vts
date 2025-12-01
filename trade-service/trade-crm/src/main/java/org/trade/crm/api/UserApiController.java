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
package org.trade.crm.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.cache.CacheKeys;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.concurrent.TimeUnit;

/**
 * 用户操作 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmApi/user")
@Api(value = "用户操作", tags = "用户操作接口")
public class UserApiController extends BladeController {

	private final IUserClient userClient;

	@Resource
	private RedisTemplate redisTemplate;

	/**
	 * 用户-验证密码
	 */
	@PostMapping("/validatePassword")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('crm:user:validatePassword')")
	@ApiOperation(value = "用户-验证密码", notes = "传入")
	public R validatePassword(@Valid @RequestBody PasswordSubmitVO passwordSubmit) {
		return userClient.validatePassword(passwordSubmit);
	}

	/**
	 * 用户-修改密码
	 */
	@ApiLog(value = "用户-修改密码")
	@PostMapping("/editPassword")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('crm:user:editPassword')")
	@ApiOperation(value = "用户-修改密码", notes = "传入")
	public R editPassword(@Valid @RequestBody PasswordSubmitVO passwordSubmit) {
		return userClient.editPassword(passwordSubmit);
	}

	/**
	 * 用户-设置语言
	 */
	@ApiLog(value = "用户-设置语言")
	@PostMapping("/setLanguage")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('crm:user:setLanguage')")
	@ApiOperation(value = "用户-设置语言", notes = "传入")
	public R setLanguage(@ApiParam(value = "语言", required = true) @NotNull @RequestParam String language) {
		// TODO 仅在此处更新语言有效
		User user = new User();
		user.setId(AuthUtil.getUserId());
		user.setLanguage(language);
		R<Boolean> setLanguage = userClient.updateUserInfo(user);
		// 更新缓存
		if (setLanguage.isSuccess()) {
			CacheUtil.put(CacheKeys.USER_LANGUAGE_KEY, "", AuthUtil.getUserId(), language);
			redisTemplate.opsForValue().set(CacheKeys.USER_LANGUAGE_KEY + AuthUtil.getUserId(), language);
		}
		return setLanguage;
	}
}
