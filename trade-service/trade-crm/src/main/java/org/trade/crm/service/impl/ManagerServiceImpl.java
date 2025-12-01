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
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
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

import javax.annotation.Resource;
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

	@Override
	public R<GoogleSecretVo> createGoogleScret(Long userId) {
		GoogleSecretVo googleSecretVo = new GoogleSecretVo();
		// 获取用户
		User user = userClient.userInfoById(userId).getData();
		if (user.getGoogleStatus().intValue() == GoogleEnum.GOOGLE_STATUS_NO.getStatus()) {
			// 未绑定
			String secretKey = GoogleAuthenticatorUtils.generateSecretKey();
			String qrBarcodeURL = GoogleAuthenticatorUtils.getQRBarcodeURL(GoogleAuthenticatorUtils.MANGE_FORMAT, user.getAccount(), secretKey);
			googleSecretVo.setSecret(secretKey);
			googleSecretVo.setQrCode(qrBarcodeURL);
			googleSecretVo.setGoogleStatus(user.getGoogleStatus());
		} else if (user.getGoogleStatus().intValue() == GoogleEnum.GOOGLE_STATUS_YES.getStatus()) {
			// 已绑定
			String qrBarcodeURL = GoogleAuthenticatorUtils.getQRBarcodeURL(GoogleAuthenticatorUtils.MANGE_FORMAT, user.getAccount(), user.getGoogleSecretKey());
			googleSecretVo.setQrCode(qrBarcodeURL);
			googleSecretVo.setSecret(user.getGoogleSecretKey());
			googleSecretVo.setGoogleStatus(user.getGoogleStatus());
		}
		return R.data(googleSecretVo);
	}

	@Override
	public Boolean verifyGoogleScret(VerifySecretDTO verifySecretDTO) {
		Long userId = verifySecretDTO.getUserId();
		if (userId == null) {
			userId = AuthUtil.getUserId();
		}
		User user = userClient.userInfoById(userId).getData();
		Boolean authcode = GoogleAuthenticatorUtils.authcode(verifySecretDTO.getGoogleCode(), verifySecretDTO.getSecret());
		Assert.isTrue(authcode, I18nUtil.language("crm.google_fail"));
		if (authcode) {
			User temp = new User();
			temp.setId(user.getId());
			temp.setGoogleStatus(GoogleEnum.GOOGLE_STATUS_YES.getStatus());
			temp.setGoogleSecretKey(verifySecretDTO.getSecret());
			R<Boolean> r = this.userClient.updateUser(temp);
			if (!r.isSuccess()) {
				log.error("修改谷歌验证绑定状态失败，参数：{}");
				throw new IllegalArgumentException("Failed to bind Google verification code");
			}
		}
		return authcode;
	}

	@Override
	public Boolean resetGoogle(ResetGoogleDTO resetGoogleDTO) {
		Long userId = resetGoogleDTO.getUserId();
		if (userId == null) {
			userId = AuthUtil.getUserId();
		}
		User user = userClient.userInfoById(userId).getData();
		user.setGoogleStatus(0);
		user.setGoogleSecretKey(null);
		R<Boolean> updateR = this.userClient.updateUser(user);
		if (!updateR.isSuccess()) {
			log.error("调用用户服务重置谷歌验证码失败");
			throw new IllegalArgumentException("Failed to reset Google verification code");
		}
		return updateR.getData();
	}

	@Override
	public Boolean checkGoogleCode(VerifyGoogleCodeDTO resetGoogleDTO) {
		User user = userClient.userInfoById(AuthUtil.getUserId()).getData();
		Boolean authcode = GoogleAuthenticatorUtils.authcode(resetGoogleDTO.getGoogleCode(), user.getGoogleSecretKey());
		Assert.isTrue(authcode, I18nUtil.language("crm.google_fail"));
		return authcode;
	}

	@Override
	public Boolean userId(Long userId) {
		R<User> userR= userClient.userInfoById(userId);
		if(userR.getData().getGoogleStatus().equals(1)){
			return true;
		}
		return false;
	}

}
