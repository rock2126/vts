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
package org.trade.crm.service.impl;

import cn.hutool.crypto.symmetric.AES;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.lang.Assert;
import jakarta.servlet.http.HttpServletRequest;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.jwt.JwtUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.enums.UserEnum;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.crm.constant.CommonConstants;
import org.trade.crm.dto.ManagerDTO;
import org.trade.crm.dto.VerifyGoogleCodeDTO;
import org.trade.crm.dto.VerifySecretDTO;
import org.trade.crm.entity.ManagerEntity;
import org.trade.crm.enums.GoogleEnum;
import org.trade.crm.mapper.ManagerMapper;
import org.trade.crm.service.IClientService;
import org.trade.crm.service.IManagerService;
import org.trade.crm.util.AesUtils;
import org.trade.crm.util.GoogleAuthenticatorUtils;
import org.trade.crm.vo.GoogleSecretVo;
import org.trade.crm.vo.ResetGoogleDTO;
import org.trade.crm.vo.save.ManagerSaveVO;
import org.trade.crm.vo.search.ManagerSearchVO;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

import static org.trade.crm.util.AesUtils.getAes;

/**
 * 经理用户 服务实现类
 *
 * @author trade
 * @since 2024-05-19
 */
@Service
public class ManagerServiceImpl extends ServiceImpl<ManagerMapper, ManagerEntity> implements IManagerService {

	@Resource
	private IUserClient userClient;
	@Autowired
	private IUserSearchClient userSearchClient;
	@Autowired
	private IClientService clientService;

	private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder();

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#managerSaveVO.account")
	public Boolean managerSave(ManagerSaveVO managerSaveVO) {
		// 验证账号、邮箱、手机号是否重复
		if (managerSaveVO.getPhone() != null && !managerSaveVO.getPhone().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(managerSaveVO.getPhone(), null));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountPhoneList = listR.getData();
			Assert.isTrue(accountPhoneList.size() == 0, I18nUtil.language("crm.phone_used_already"));
		} else managerSaveVO.setPhone(null);
		if (managerSaveVO.getEmail() != null && !managerSaveVO.getEmail().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(managerSaveVO.getEmail(), null));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountEmailList = listR.getData();
			Assert.isTrue(accountEmailList.size() == 0, I18nUtil.language("crm.email_used_already"));
		} else managerSaveVO.setEmail(null);
		// 验证账号是否重复
		R<UserInfo> userInfoR = userClient.userInfo("000000", managerSaveVO.getAccount());
		Assert.isTrue(userInfoR.isSuccess() && userInfoR.getData() == null, I18nUtil.language("crm.account_already_exists"));

		// TODO 生成客户UID，管理账户Account前端填写，验证重复

		// 保存经理
		ManagerEntity managerEntity = new ManagerEntity();
		BeanUtils.copyProperties(managerSaveVO, managerEntity);
		boolean save = super.saveOrUpdate(managerEntity);

		if (save) {
			// 保存用户
			User user = new User();
			BeanUtils.copyProperties(managerSaveVO, user);
			user.setPhoneAreaCode(managerSaveVO.getPhoneAreaCode());
			user.setId(managerEntity.getId());
			user.setUserType(UserEnum.WEB.getCategory());
			// TODO 默认部门ID、岗位ID、角色ID
			user.setDeptId("1123598813738675202");
			user.setPostId("1792045761471467521");
			user.setCreateTime(new Date());
			if (managerSaveVO.getRoleId() == null) user.setRoleId("1792379483752243201");
			R<Boolean> saveUserR = userClient.saveUser(user);
			Assert.isTrue(saveUserR.getCode() == 200 && saveUserR.getData(), saveUserR.getMsg());
		}
		return save;
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#managerSaveVO.account")
	public Boolean managerUpdate(ManagerSaveVO managerSaveVO) {
		ManagerEntity managerEntity = super.getById(managerSaveVO.getId());

		// 验证账号、邮箱、手机号是否重复
		if (managerSaveVO.getPhone() != null && !managerSaveVO.getPhone().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(managerSaveVO.getPhone(), managerEntity.getId()));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountPhoneList = listR.getData();
			Assert.isTrue(accountPhoneList.size() == 0, I18nUtil.language("crm.phone_used_already"));
		} else managerSaveVO.setPhone(null);
		if (managerSaveVO.getEmail() != null && !managerSaveVO.getEmail().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(managerSaveVO.getEmail(), managerEntity.getId()));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountEmailList = listR.getData();
			Assert.isTrue(accountEmailList.size() == 0, I18nUtil.language("crm.email_used_already"));
		} else managerSaveVO.setEmail(null);
		// 验证账号是否重复
		R<UserInfo> userInfoR = userClient.userInfo("000000", managerSaveVO.getAccount());
		Assert.isTrue((userInfoR.isSuccess() && userInfoR.getData() == null)
				|| (userInfoR.isSuccess() && userInfoR.getData() != null && userInfoR.getData().getUser().getId().equals(managerEntity.getId())),
			I18nUtil.language("crm.account_already_exists"));

		// 保存经理
		BeanUtils.copyProperties(managerSaveVO, managerEntity);
		boolean update = super.saveOrUpdate(managerEntity);

		if (update) {
			// 保存用户
			User user = new User();
			BeanUtils.copyProperties(managerSaveVO, user);
			user.setPhoneAreaCode(managerSaveVO.getPhoneAreaCode());
			R<Boolean> updateUserR = userClient.updateUser(user);
			Assert.isTrue(updateUserR.getCode() == 200 && updateUserR.getData(), updateUserR.getMsg());
		}
		return update;
	}

	@Override
	public R<Boolean> managerDelete(String ids) {
		return userClient.removeUser(ids);
	}

	@Override
	public Boolean operateAuth(Long clientId, Long managerId) {
		Integer count = baseMapper.operateAuth(clientId, managerId);
		return count > 0;
	}

	@Override
	public IPage<ManagerDTO> selectManagerPage(IPage<ManagerDTO> page, ManagerSearchVO managerSearch) {
		return page.setRecords(baseMapper.selectManagerPage(page, managerSearch));
	}

	private static final String TWO_FACTOR_PENDING_KEY_PREFIX = "blade:token:2fa:pending:";
	private static final String TWO_FACTOR_REFRESH_LINK_PREFIX = "blade:token:2fa:refresh-link:";
	private static final String TWO_FACTOR_BIND_SECRET_PREFIX = "blade:token:2fa:bind-secret:";
	private static final String TWO_FACTOR_FAIL_COUNT_PREFIX = "blade:token:2fa:fail:";
	private static final int TWO_FACTOR_BIND_SECRET_TTL_SECONDS = 900;
	private static final int TWO_FACTOR_MAX_FAIL_ATTEMPTS = 5;
	private static final int TWO_FACTOR_FAIL_WINDOW_SECONDS = 300;

	/**
	 * 校验目标用户归属：默认仅允许本人操作，超级管理员可代为管理其他系统用户
	 */
	private Long resolveAuthorizedTargetUserId(Long requestedUserId, boolean allowAdminForOthers) {
		Long currentUserId = AuthUtil.getUserId();
		if (currentUserId == null) {
			throw new ServiceException("登录状态已失效，请重新登录");
		}
		if (requestedUserId == null || requestedUserId.equals(currentUserId)) {
			return currentUserId;
		}
		if (allowAdminForOthers && AuthUtil.isAdministrator()) {
			return requestedUserId;
		}
		throw new ServiceException("无权操作其他用户的谷歌验证器");
	}

	private void checkTwoFactorRateLimit(Long userId) {
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		if (redisTemplate == null || userId == null) {
			return;
		}
		Object raw = redisTemplate.opsForValue().get(TWO_FACTOR_FAIL_COUNT_PREFIX + userId);
		if (raw != null) {
			try {
				int fails = Integer.parseInt(String.valueOf(raw));
				if (fails >= TWO_FACTOR_MAX_FAIL_ATTEMPTS) {
					throw new ServiceException("验证码错误次数过多，请 5 分钟后再试");
				}
			} catch (NumberFormatException ignored) {
				// ignore malformed counter
			}
		}
	}

	private void recordTwoFactorFailure(Long userId) {
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		if (redisTemplate == null || userId == null) {
			return;
		}
		String key = TWO_FACTOR_FAIL_COUNT_PREFIX + userId;
		Long count = redisTemplate.opsForValue().increment(key, 1);
		if (count != null && count == 1L) {
			redisTemplate.expire(key, TWO_FACTOR_FAIL_WINDOW_SECONDS, TimeUnit.SECONDS);
		}
	}

	private void clearTwoFactorFailure(Long userId) {
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		if (redisTemplate == null || userId == null) {
			return;
		}
		redisTemplate.delete(TWO_FACTOR_FAIL_COUNT_PREFIX + userId);
	}

	private void clearCurrentTokenPendingTwoFactor() {
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		HttpServletRequest request = WebUtil.getRequest();
		if (redisTemplate == null || request == null) {
			return;
		}
		String auth = request.getHeader("Blade-Auth");
		if (StringUtil.isBlank(auth)) {
			auth = request.getParameter("Blade-Auth");
		}
		if (StringUtil.isBlank(auth)) {
			return;
		}
		String token = JwtUtil.getToken(auth);
		Claims claims = JwtUtil.parseJWT(token);
		if (claims == null || StringUtil.isBlank(claims.getId())) {
			return;
		}
		String jti = claims.getId();
		redisTemplate.delete(TWO_FACTOR_PENDING_KEY_PREFIX + jti);
		Object linkedRefreshJti = redisTemplate.opsForValue().get(TWO_FACTOR_REFRESH_LINK_PREFIX + jti);
		if (linkedRefreshJti != null) {
			redisTemplate.delete(TWO_FACTOR_PENDING_KEY_PREFIX + String.valueOf(linkedRefreshJti));
			redisTemplate.delete(TWO_FACTOR_REFRESH_LINK_PREFIX + jti);
		}
	}

	@Override
	public R<GoogleSecretVo> createGoogleScret(Long userId) {
		Long targetUserId = resolveAuthorizedTargetUserId(userId, true);
		GoogleSecretVo googleSecretVo = new GoogleSecretVo();
		User user = userClient.userInfoById(targetUserId).getData();
		if (user == null) {
			throw new ServiceException("用户不存在");
		}
		Integer status = user.getGoogleStatus() == null ? GoogleEnum.GOOGLE_STATUS_NO.getStatus() : user.getGoogleStatus();
		if (status.intValue() == GoogleEnum.GOOGLE_STATUS_NO.getStatus()) {
			// 未绑定：生成新的加密安全随机密钥并暂存服务端 Redis（15 分钟有效）
			String secretKey = GoogleAuthenticatorUtils.generateSecretKey();
			String qrBarcodeURL = GoogleAuthenticatorUtils.getQRBarcodeURL(GoogleAuthenticatorUtils.MANGE_FORMAT, user.getAccount(), secretKey);
			RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
			if (redisTemplate != null) {
				redisTemplate.opsForValue().set(
					TWO_FACTOR_BIND_SECRET_PREFIX + targetUserId,
					secretKey,
					TWO_FACTOR_BIND_SECRET_TTL_SECONDS,
					TimeUnit.SECONDS
				);
			}
			googleSecretVo.setSecret(secretKey);
			googleSecretVo.setQrCode(qrBarcodeURL);
			googleSecretVo.setGoogleStatus(status);
		} else {
			// 已绑定：禁止再次明文下发密钥或二维码，防止密钥泄露
			googleSecretVo.setGoogleStatus(GoogleEnum.GOOGLE_STATUS_YES.getStatus());
		}
		return R.data(googleSecretVo);
	}

	@Override
	public Boolean verifyGoogleScret(VerifySecretDTO verifySecretDTO) {
		Long targetUserId = resolveAuthorizedTargetUserId(verifySecretDTO.getUserId(), true);
		checkTwoFactorRateLimit(targetUserId);
		User user = userClient.userInfoById(targetUserId).getData();
		if (user == null) {
			throw new ServiceException("用户不存在");
		}
		if (Integer.valueOf(GoogleEnum.GOOGLE_STATUS_YES.getStatus()).equals(user.getGoogleStatus())) {
			throw new ServiceException("该账号已绑定谷歌验证器，请先解绑后再重新绑定");
		}

		String secretToVerify = verifySecretDTO.getSecret();
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		if (redisTemplate != null) {
			Object pendingSecretObj = redisTemplate.opsForValue().get(TWO_FACTOR_BIND_SECRET_PREFIX + targetUserId);
			if (pendingSecretObj == null) {
				throw new ServiceException("绑定密钥已过期，请刷新二维码后重试");
			}
			String pendingSecret = String.valueOf(pendingSecretObj);
			if (!pendingSecret.equals(secretToVerify)) {
				throw new ServiceException("绑定密钥不匹配，请刷新二维码后重试");
			}
			secretToVerify = pendingSecret;
		}

		Boolean authcode = GoogleAuthenticatorUtils.authcode(verifySecretDTO.getGoogleCode(), secretToVerify);
		if (!Boolean.TRUE.equals(authcode)) {
			recordTwoFactorFailure(targetUserId);
			Assert.isTrue(false, I18nUtil.language("crm.google_fail"));
		}

		User temp = new User();
		temp.setId(user.getId());
		temp.setGoogleStatus(GoogleEnum.GOOGLE_STATUS_YES.getStatus());
		temp.setGoogleSecretKey(secretToVerify);
		R<Boolean> r = this.userClient.updateUser(temp);
		if (!r.isSuccess()) {
			log.error("修改谷歌验证绑定状态失败，userId：" + targetUserId);
			throw new IllegalArgumentException("Failed to bind Google verification code");
		}
		clearTwoFactorFailure(targetUserId);
		if (redisTemplate != null) {
			redisTemplate.delete(TWO_FACTOR_BIND_SECRET_PREFIX + targetUserId);
		}
		return true;
	}

	@Override
	public Boolean resetGoogle(ResetGoogleDTO resetGoogleDTO) {
		Long currentUserId = AuthUtil.getUserId();
		Long targetUserId = resolveAuthorizedTargetUserId(resetGoogleDTO.getUserId(), true);
		User user = userClient.userInfoById(targetUserId).getData();
		if (user == null) {
			throw new ServiceException("用户不存在");
		}

		boolean isSelfUnbind = targetUserId.equals(currentUserId);
		if (isSelfUnbind && Integer.valueOf(GoogleEnum.GOOGLE_STATUS_YES.getStatus()).equals(user.getGoogleStatus())) {
			checkTwoFactorRateLimit(targetUserId);
			if (StringUtil.isBlank(resetGoogleDTO.getGoogleCode())) {
				throw new ServiceException("请输入当前 6 位谷歌验证码后再解除绑定");
			}
			Boolean verified = GoogleAuthenticatorUtils.authcode(resetGoogleDTO.getGoogleCode(), user.getGoogleSecretKey());
			if (!Boolean.TRUE.equals(verified)) {
				recordTwoFactorFailure(targetUserId);
				Assert.isTrue(false, I18nUtil.language("crm.google_fail"));
			}
		}

		User update = new User();
		update.setId(user.getId());
		update.setGoogleStatus(GoogleEnum.GOOGLE_STATUS_NO.getStatus());
		update.setGoogleSecretKey("");
		R<Boolean> updateR = this.userClient.updateUser(update);
		if (!updateR.isSuccess()) {
			log.error("调用用户服务重置谷歌验证码失败，userId：" + targetUserId);
			throw new IllegalArgumentException("Failed to reset Google verification code");
		}
		clearTwoFactorFailure(targetUserId);
		RedisTemplate<String, Object> redisTemplate = JwtUtil.getRedisTemplate();
		if (redisTemplate != null) {
			redisTemplate.delete(TWO_FACTOR_BIND_SECRET_PREFIX + targetUserId);
		}
		return updateR.getData();
	}

	@Override
	public Boolean checkGoogleCode(VerifyGoogleCodeDTO resetGoogleDTO) {
		Long currentUserId = AuthUtil.getUserId();
		if (currentUserId == null) {
			throw new ServiceException("登录状态已失效，请重新登录");
		}
		checkTwoFactorRateLimit(currentUserId);
		User user = userClient.userInfoById(currentUserId).getData();
		if (user == null || StringUtil.isBlank(user.getGoogleSecretKey())) {
			throw new ServiceException("当前账号未绑定谷歌验证器");
		}
		Boolean authcode = GoogleAuthenticatorUtils.authcode(resetGoogleDTO.getGoogleCode(), user.getGoogleSecretKey());
		if (!Boolean.TRUE.equals(authcode)) {
			recordTwoFactorFailure(currentUserId);
			Assert.isTrue(false, I18nUtil.language("crm.google_fail"));
		}
		clearTwoFactorFailure(currentUserId);
		clearCurrentTokenPendingTwoFactor();
		return true;
	}

	@Override
	public Boolean userId(Long userId) {
		Long targetUserId = resolveAuthorizedTargetUserId(userId, true);
		R<User> userR = userClient.userInfoById(targetUserId);
		if (userR.getData() == null) {
			return false;
		}
		Integer googleStatus = userR.getData().getGoogleStatus();
		return googleStatus != null && googleStatus.equals(1);
	}

}
