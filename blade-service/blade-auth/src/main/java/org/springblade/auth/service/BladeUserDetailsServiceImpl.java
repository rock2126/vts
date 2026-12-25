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
package org.springblade.auth.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.jsonwebtoken.Claims;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.auth.constant.AuthConstant;
import org.springblade.auth.utils.TokenUtil;
import org.springblade.auth.vo.TemplateMessageVO;
import org.springblade.common.cache.CacheNames;
import org.springblade.common.cache.CacheKeys;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.jwt.JwtUtil;
import org.springblade.core.jwt.props.JwtProperties;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.*;
import org.springblade.system.cache.ParamCache;
import org.springblade.system.entity.Tenant;
import org.springblade.system.feign.ISysClient;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.enums.UserEnum;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.trade.payment.LoginUserVO;
import org.trade.payment.dto.UserInfoReqDTO;
import org.trade.payment.feign.IUserInfoClient;
import org.trade.payment.vo.UserInfoVO;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户信息
 *
 * @author Chill
 */
@Slf4j
@Service
@AllArgsConstructor
public class BladeUserDetailsServiceImpl implements UserDetailsService {

	public static final Integer FAIL_COUNT = 5;
	public static final String FAIL_COUNT_VALUE = "account.failCount";

	private final IUserClient userClient;
	private final IUserInfoClient userInfoClient;
	private final IUserSearchClient userSearchClient;
	private final ISysClient sysClient;

	private final BladeRedis bladeRedis;
	private final BladeLogger bladeLogger;
	private final JwtProperties jwtProperties;
	private final RedisTemplate redisTemplate;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Override
	@SneakyThrows
	public BladeUserDetails loadUserByUsername(String username) {
		// 账号、邮箱和手机号统一解析为登录账号
		// 获取用户类型
		HttpServletRequest request = WebUtil.getRequest();
		String userType = Func.toStr(request.getHeader(TokenUtil.USER_TYPE_HEADER_KEY), TokenUtil.DEFAULT_USER_TYPE);
		if (!userType.equals("agent")) {
			R<List<String>> accountListR = userSearchClient.selectUserAccount(new SelectUserAccountVO(username, null));
			if (!accountListR.isSuccess() || accountListR.getData() == null || accountListR.getData().size() == 0) {
				throw new BadCredentialsException(I18nUtil.language("auth.account_or_password_error"));
			}
			username = accountListR.getData().get(0);
		} else {
			UserInfoReqDTO userInfoReqDTO = new UserInfoReqDTO();
			userInfoReqDTO.setUserName(username);
			R<LoginUserVO> userInfoVOR = userInfoClient.getUserAccount(userInfoReqDTO);
			LoginUserVO loginUserVO = userInfoVOR.getData();
			if (null == loginUserVO || StringUtil.isEmpty(loginUserVO.getUserUid())) {
				throw new BadCredentialsException(I18nUtil.language("auth.account_or_password_error"));
			}
			if (loginUserVO.getUserType().equals("1")) {
				throw new BadCredentialsException("此功能仅限代理用户使用，请先联系客服开通代理权限。");
			}
			username = loginUserVO.getUserUid();
		}
		// 获取用户绑定ID
		String headerDept = request.getHeader(TokenUtil.DEPT_HEADER_KEY);
		String headerRole = request.getHeader(TokenUtil.ROLE_HEADER_KEY);
		// 获取租户ID
		String headerTenant = request.getHeader(TokenUtil.TENANT_HEADER_KEY);
		String paramTenant = request.getParameter(TokenUtil.TENANT_PARAM_KEY);
		String password = request.getParameter(TokenUtil.PASSWORD_KEY);
		String grantType = request.getParameter(TokenUtil.GRANT_TYPE_KEY);
		// 判断租户请求头
		if (StringUtil.isAllBlank(headerTenant, paramTenant)) {
			throw new BadCredentialsException(TokenUtil.TENANT_NOT_FOUND);
		}
		// 判断令牌合法性
		if (!judgeRefreshToken(grantType, request)) {
			throw new BadCredentialsException(TokenUtil.TOKEN_NOT_PERMISSION);
		}
		// 指定租户ID
		String tenantId = StringUtil.isBlank(headerTenant) ? paramTenant : headerTenant;
		// 判断登录是否锁定
		int count = getFailCount(tenantId, username, userType);
		int failCount = Func.toInt(ParamCache.getValue(FAIL_COUNT_VALUE + userType), FAIL_COUNT);
		if (count >= failCount) {
			throw new BadCredentialsException(TokenUtil.USER_HAS_TOO_MANY_FAILS);
		}
		// 获取租户信息
		R<Tenant> tenant = sysClient.getTenant(tenantId);
		if (tenant.isSuccess()) {
			if (TokenUtil.judgeTenant(tenant.getData())) {
				throw new BadCredentialsException(TokenUtil.USER_HAS_NO_TENANT_PERMISSION);
			}
		} else {
			throw new BadCredentialsException(TokenUtil.USER_HAS_NO_TENANT);
		}
		// 远程调用返回数据
		R<UserInfo> result;
		// 根据不同用户类型调用对应的接口返回数据，用户可自行拓展
		if (userType.equals(UserEnum.WEB.getName())) {
			result = userClient.userInfo(tenantId, username, UserEnum.WEB.getName());
		} else if (userType.equals(UserEnum.APP.getName())) {
			result = userClient.userInfo(tenantId, username, UserEnum.APP.getName());
		} else if (userType.equals("agent")) {
			// 代理商登录
			UserInfoReqDTO userInfoReqDTO = new UserInfoReqDTO();
			userInfoReqDTO.setTenantId(tenantId);
			userInfoReqDTO.setUserName(username);
			R<UserInfoVO> usersEntityR = userInfoClient.getUserInfo(userInfoReqDTO);
			UserInfoVO agentInfo = (usersEntityR != null && usersEntityR.isSuccess()) ? usersEntityR.getData() : null;
			if (agentInfo == null || agentInfo.getId() == null) {
				setFailCount(tenantId, username, count, userType);
				throw new BadCredentialsException(I18nUtil.language("auth.account_or_password_error"));
			}
			if (Integer.valueOf(1).equals(agentInfo.getIsDeleted())) {
				throw new UsernameNotFoundException(TokenUtil.USER_DISABLED);
			}
			String clientIdFromHeader = TokenUtil.getClientIdFromHeader();
			if (clientIdFromHeader != null && clientIdFromHeader.endsWith("manager")) {
				throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			}
			if (grantType != null && !grantType.equals(TokenUtil.REFRESH_TOKEN_KEY)
				&& (agentInfo.getPassword() == null || !agentInfo.getPassword().equals(DigestUtil.hex(password)))) {
				setFailCount(tenantId, username, count, userType);
				throw new BadCredentialsException(I18nUtil.language("auth.account_or_password_error"));
			}
			UserInfo userInfoVO = new UserInfo();
			BeanUtils.copyProperties(agentInfo, userInfoVO);
			result = R.data(userInfoVO);
		} else {
			result = userClient.userInfo(tenantId, username, UserEnum.OTHER.getName());
		}
		if (userType.equals("agent")) {
			UserInfo userInfo = result.getData();
			if (null == userInfo || userInfo.getId() == null) {
				throw new BadCredentialsException(I18nUtil.language("auth.account_or_password_error"));
			}
			bladeLogger.info("login", username + "(agent)登录成功！");
			// 密码校验通过后清除登录错误次数
			delFailCount(tenantId, username, userType);
			return new BladeUserDetails(userInfo.getId(),
				tenantId, StringPool.EMPTY, userInfo.getUserName(), userInfo.getUserName(), null, null, null, Func.join(userInfo.getRoles()), Func.toStr(null, TokenUtil.DEFAULT_AVATAR),
				username, AuthConstant.ENCRYPT + userInfo.getPassword(), Kv.create().setAll(userInfo.getDetail()).set("imPrincipal", "agent"), true, true, true, true,
				AuthorityUtils.commaSeparatedStringToAuthorityList(Func.join(result.getData().getRoles())));
		}
		// 判断返回信息
		if (result.isSuccess() && !(userType.equals("agent"))) {
			UserInfo userInfo = result.getData();
			if (userInfo == null) throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			User user = userInfo.getUser();
			// 用户不存在
			if (user == null || user.getId() == null) {
				setFailCount(tenantId, username, count, userType);
				throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			}
			// 用户已禁用
			if (user.getStatus() == 0) throw new UsernameNotFoundException(TokenUtil.USER_DISABLED);
			// 判断用户角色是否可以登录应用ID
			String clientIdFromHeader = TokenUtil.getClientIdFromHeader();
			if (userInfo.getRoles().contains("client")) {
				if (!clientIdFromHeader.endsWith("client"))
					throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			} else {
				if (clientIdFromHeader.endsWith("client"))
					throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			}
			// 用户存在但密码错误,超过次数则锁定账号
			if (grantType != null && !grantType.equals(TokenUtil.REFRESH_TOKEN_KEY) && !user.getPassword().equals(DigestUtil.hex(password))) {
				setFailCount(tenantId, username, count, userType);
				throw new UsernameNotFoundException(TokenUtil.USER_NOT_FOUND);
			}
			// 用户角色不存在
			if (Func.isEmpty(userInfo.getRoles())) {
				throw new BadCredentialsException(TokenUtil.USER_HAS_NO_ROLE);
			}
			// 多部门情况下指定单部门
			if (Func.isNotEmpty(headerDept) && user.getDeptId().contains(headerDept)) {
				user.setDeptId(headerDept);
			}
			// 多角色情况下指定单角色
			if (Func.isNotEmpty(headerRole) && user.getRoleId().contains(headerRole)) {
				R<List<String>> roleResult = sysClient.getRoleAliases(headerRole);
				if (roleResult.isSuccess()) {
					userInfo.setRoles(roleResult.getData());
				}
				user.setRoleId(headerRole);
			}
			// 记录登录日志
			bladeLogger.info("login", username + "登录成功！");

			// 成功更新最后登录时间
			String ip = WebUtil.getIP();
			R<Boolean> updateLoginTimeR = userClient.updateUserLogin(user.getId(), ip);
			log.warn("{} 更新登录时间：{}, IP：{}", user.getId(), JSON.toJSONString(updateLoginTimeR), ip);
			// 成功则清除登录错误次数
			delFailCount(tenantId, username, userType);
			// Synchronize the page locale before enqueueing the login notification.
			String language = request.getHeader("Language");
			if (StringUtil.isBlank(language)) language = user.getLanguage();
			if (!StringUtil.isBlank(language)) {
				CacheUtil.put(CacheKeys.USER_LANGUAGE_KEY, "", user.getId(), language);
				redisTemplate.opsForValue().set(CacheKeys.USER_LANGUAGE_KEY + user.getId(), language);
			}
			String key = AuthConstant.LOGIN_COUNT + user.getId();
			Long longCount = redisTemplate.opsForValue().increment(key, 1);
			if (longCount == 1) {
				// 首次登录：设置 TTL 防止 Redis 刷新后重复发送欢迎消息
				redisTemplate.expire(key, 3650, TimeUnit.DAYS);
				sendLoginMsg(user);
			}
			return new BladeUserDetails(user.getId(),
				user.getTenantId(), StringPool.EMPTY, user.getName(), user.getRealName(), user.getDeptId(), user.getPostId(), user.getRoleId(), Func.join(userInfo.getRoles()), Func.toStr(user.getAvatar(), TokenUtil.DEFAULT_AVATAR),
				username, AuthConstant.ENCRYPT + user.getPassword(), Kv.create().setAll(userInfo.getDetail()).set("imPrincipal", "user").set("googleStatus", user.getGoogleStatus()), true, true, true, true,
				AuthorityUtils.commaSeparatedStringToAuthorityList(Func.join(result.getData().getRoles())));
		} else {
			throw new UsernameNotFoundException(result.getMsg());
		}
	}

	private void sendLoginMsg(User user) {
		JSONObject jsonParam = new JSONObject();
		// 优先显示手机号，其次邮箱，最后用 account
		String displayId = !StringUtil.isEmpty(user.getPhone()) ? user.getPhone()
				: !StringUtil.isEmpty(user.getEmail()) ? user.getEmail()
				: user.getAccount();
		jsonParam.put("userUid", displayId);
		TemplateMessageVO templateMessage = new TemplateMessageVO(user.getId(), MessagePushEnum.LOGIN.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, JSON.toJSONString(templateMessage));
		if(!StringUtil.isEmpty(user.getEmail())){
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.LOGIN.getCode(), jsonParam.toJSONString(), null);
			rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, JSON.toJSONString(templateEmail));
		}
	}


	/**
	 * 获取账号错误次数
	 *
	 * @param tenantId 租户id
	 * @param username 账号
	 * @return int
	 */
	private int getFailCount(String tenantId, String username, String userType) {
		return Func.toInt(bladeRedis.get(CacheNames.tenantKey(tenantId, CacheNames.USER_FAIL_KEY + userType, username)), 0);
	}

	/**
	 * 设置账号错误次数
	 *
	 * @param tenantId 租户id
	 * @param username 账号
	 * @param count    次数
	 */
	private void setFailCount(String tenantId, String username, int count, String userType) {
		bladeRedis.setEx(CacheNames.tenantKey(tenantId, CacheNames.USER_FAIL_KEY + userType, username), count + 1, Duration.ofMinutes(30));
	}

	/**
	 * 清空账号错误次数
	 *
	 * @param tenantId 租户id
	 * @param username 账号
	 */
	private void delFailCount(String tenantId, String username, String userType) {
		bladeRedis.del(CacheNames.tenantKey(tenantId, CacheNames.USER_FAIL_KEY + userType, username));
	}

	/**
	 * 校验refreshToken合法性
	 *
	 * @param grantType 认证类型
	 * @param request   请求
	 */
	private boolean judgeRefreshToken(String grantType, HttpServletRequest request) {
		if (jwtProperties.getState() && jwtProperties.getSingle() && StringUtil.equals(grantType, TokenUtil.REFRESH_TOKEN_KEY)) {
			String refreshToken = request.getParameter(TokenUtil.REFRESH_TOKEN_KEY);
			Claims claims = JwtUtil.parseJWT(refreshToken);
			String tenantId = String.valueOf(claims.get("tenant_id"));
			String clientId = String.valueOf(claims.get("client_id"));
			String userId = String.valueOf(claims.get("user_id"));
			String token = JwtUtil.getRefreshToken(tenantId, clientId, userId, refreshToken);
			return StringUtil.equalsIgnoreCase(token, refreshToken);
		}
		return true;
	}


}
