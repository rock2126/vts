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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.entity.UserInfo;
import org.springblade.system.enums.UserEnum;
import org.springblade.system.feign.ISysClient;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springblade.common.cache.CacheKeys;
import org.springblade.core.cache.utils.CacheUtil;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.IAccountGroupClient;
import org.trade.core.vo.AccountGroupVO;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.save.AccountCreateVO;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.constant.MockConstant;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.entity.OperationChannelRelayion;
import org.trade.crm.enums.UsableStatus;
import org.trade.crm.mapper.ClientMapper;
import org.trade.crm.mapper.OperationChannelRelayionMapper;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.service.IClientService;
import org.trade.crm.service.IKycAuthService;
import org.trade.crm.service.IUserService;
import org.trade.crm.vo.UserDetailVO;
import org.trade.crm.vo.detail.ClientGroupDetailVO;
import org.trade.crm.vo.save.*;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.detail.ClientUserVO;
import org.trade.crm.vo.page.ClientPageVO;
import org.trade.crm.vo.search.ClientSearchVO;
import org.trade.crm.wrapper.ClientGroupWrapper;
import org.trade.crm.wrapper.ClientWrapper;

import jakarta.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 客户 服务实现类
 *
 * @author trade
 * @since 2024-05-20
 */
@Service
@RefreshScope
@Slf4j
public class ClientServiceImpl extends ServiceImpl<ClientMapper, ClientEntity> implements IClientService {

	@Autowired
	private IUserClient userClient;
	@Autowired
	private IUserSearchClient userSearchClient;
	@Autowired
	private IAccountClient accountClient;
	@Autowired
	private ISysClient sysClient;
	@Autowired
	private IClientGroupService clientGroupService;

	@Autowired
	@Lazy
	private IKycAuthService kycAuthService;

	@Resource
	private IUserService userService;

	@Autowired
	private RedisTemplate redisTemplate;

	@Autowired
	private IAccountGroupClient accountGroupClient;

	@Autowired
	private OperationChannelRelayionMapper operationChannelRelayionMapper;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Override
	public ClientUserVO clientUser(Long id) {
		ClientEntity client = super.getById(id);
		Assert.notNull(client, I18nUtil.language("validate.not_null", "client"));
		R<User> userR = userClient.userInfoById(id);
		Assert.isTrue(userR.isSuccess() && userR.getData() != null, I18nUtil.language("validate.not_null", "userR"));

		ClientUserVO clientUser = new ClientUserVO();
		BeanUtils.copyProperties(client, clientUser);
		clientUser.setUserInfo(userR.getData());

		return clientUser;
	}

	@Override
	public ClientDetailVO detail(Long clientId) {
		// 查询客户信息
		ClientSearchVO clientSearch = new ClientSearchVO();
		clientSearch.setClientId(clientId);
		ClientDetailVO clientDetail = getClientDetailVO(clientSearch);

		// 客户组信息
		ClientGroupEntity clientGroup = clientGroupService.getById(clientDetail.getClientGroupId());
		ClientGroupDetailVO clientGroupDetail = new ClientGroupDetailVO();
		BeanUtils.copyProperties(clientGroup, clientGroupDetail);
		clientDetail.setClientGroup(clientGroupDetail);

		return clientDetail;
	}

	private ClientDetailVO getClientDetailVO(ClientSearchVO clientSearch) {
		Query query = new Query().setCurrent(1).setSize(10);
		IPage<ClientPageVO> pages = selectClientPage(Condition.getPage(query), clientSearch);
		Assert.isTrue(pages.getTotal() > 0, I18nUtil.language("validate.not_null", "clientSearch"));
		ClientPageVO clientPageVO = pages.getRecords().get(0);

		ClientDetailVO clientDetail = new ClientDetailVO();
		BeanUtils.copyProperties(clientPageVO, clientDetail);

		// 查询客户账户统计信息
		R<List<AccountCountVO>> listR = accountClient.accountCount(clientDetail.getId());
		Assert.isTrue(listR.isSuccess() && listR.getData() != null, I18nUtil.language("crm.client_account_statistics_fail"));
		AccountCountVO clientAccountCount = new AccountCountVO();
		clientAccountCount.setId(clientDetail.getId());
		for (AccountCountVO accountCountVO : listR.getData()) {
			clientAccountCount.setAvailableBalance(clientAccountCount.getAvailableBalance().add(accountCountVO.getAvailableBalance()));
			clientAccountCount.setTotalTradeVolume(clientAccountCount.getTotalTradeVolume().add(accountCountVO.getTotalTradeVolume()));
			clientAccountCount.setTotalProfitLoss(clientAccountCount.getTotalProfitLoss().add(accountCountVO.getTotalProfitLoss()));
			clientAccountCount.setTotalDeposit(clientAccountCount.getTotalDeposit().add(accountCountVO.getTotalDeposit()));
			clientAccountCount.setTotalWithdrawal(clientAccountCount.getTotalWithdrawal().add(accountCountVO.getTotalWithdrawal()));
		}
		clientDetail.setAccountCount(clientAccountCount);
		return clientDetail;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientSaveVO.phone + '-' + #clientSaveVO.email")
	public String clientSave(ClientSaveVO clientSaveVO) {
		log.info("客户用户新增入参={}", JSON.toJSONString(clientSaveVO));
		// 验证账号、邮箱、手机号是否重复
		if (clientSaveVO.getPhone() != null && !clientSaveVO.getPhone().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientSaveVO.getPhone(), null));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountPhoneList = listR.getData();
			Assert.isTrue(accountPhoneList.size() == 0, I18nUtil.language("crm.phone_used_already"));
		} else clientSaveVO.setPhone(null);
		if (clientSaveVO.getEmail() != null && !clientSaveVO.getEmail().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientSaveVO.getEmail(), null));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountEmailList = listR.getData();
			Assert.isTrue(accountEmailList.size() == 0, I18nUtil.language("crm.email_used_already"));
		} else clientSaveVO.setEmail(null);

		// 生成客户UID
		R<UserInfo> userInfoR = null;
		String uid = null;
		do {
			uid = String.valueOf(ThreadLocalRandom.current().nextInt(80000000, 90000000));
			// 验证生成UID账号是否重复
			userInfoR = userClient.userInfo("000000", uid);
			Assert.notNull(userInfoR, I18nUtil.language("validate.not_null", "userInfoR"));
			Assert.isTrue(userInfoR.isSuccess(), I18nUtil.language("validate.not_null", "userInfo"));
			// null-to-empty Jackson配置会将null数据序列化为{}，故需检查UserInfo.user字段而非data本身
		} while (userInfoR.getData() != null && userInfoR.getData().getUser() != null);
		Assert.notNull(uid, I18nUtil.language("crm.create_user_uid_fail"));

		// 保存客户
		ClientEntity clientEntity = new ClientEntity();
		BeanUtils.copyProperties(clientSaveVO, clientEntity);
		boolean save = super.saveOrUpdate(clientEntity);

		if (save) {
			// 保存用户
			User user = new User();
			BeanUtils.copyProperties(clientSaveVO, user);
			user.setPhoneAreaCode(clientSaveVO.getPhoneAreaCode());
			user.setAccount(uid);
			user.setLanguage(LocaleContextHolder.getLocale().toLanguageTag());
			user.setId(clientEntity.getId());
			user.setUserType(UserEnum.WEB.getCategory());
			if (null != clientSaveVO.getUserType()) {
				//代理商邀请用户类型不能创建交易账户，默认只有WEB可以创建
				user.setUserType(clientSaveVO.getUserType());
			}
			user.setStatus(clientSaveVO.getStatus() == null ? Integer.valueOf(UsableStatus.ENABLE.getCode()) : Integer.valueOf(clientSaveVO.getStatus().getCode()));
			// TODO 默认部门ID、岗位ID、角色ID
			user.setDeptId("1792377724824723458");
			user.setPostId("1792378801921990658");
			user.setRoleId("1792377441658871810");
			user.setCreateTime(new Date());
			R<Boolean> saveUserIdR = userClient.saveUser(user);
			Assert.isTrue(saveUserIdR.getCode() == 200 && saveUserIdR.getData(), saveUserIdR.getMsg());
			// Set the notification locale before registration notifications enter the queue.
			CacheUtil.put(CacheKeys.USER_LANGUAGE_KEY, "", user.getId(), user.getLanguage());
			redisTemplate.opsForValue().set(CacheKeys.USER_LANGUAGE_KEY + user.getId(), user.getLanguage());
		}
		log.info("客户用户新增结果={}", uid);
		// 根据排序查询真实账户组和模拟账户组中的第一个，并创建交易账户，如果通过邀请码进来的，这里需要创建邀请参数的账户组
		try {
			//如果是代理商邀请用户类型,只有固定的交易账户组ID
			if (null != clientSaveVO.getUserType() && clientSaveVO.getUserType().equals(UserEnum.AGENT_USER.getCategory())) {
				R<String> stringR = accountGroupClient.getAccountGroup(clientSaveVO.getAccountGroupId());
				AccountGroupEntity accountGroupEntity = com.alibaba.fastjson2.JSON.parseObject(stringR.getData(), AccountGroupEntity.class);
				R<AccountEntity> accountR = accountClient.addAccount(new AccountCreateVO(clientEntity.getId(), accountGroupEntity.getId(), accountGroupEntity.getGroupName(), null));
				if (accountR.isSuccess() && accountR.getData() != null) {
					log.info("客户ID：{}，创建真实账户成功：{}", clientEntity.getId(), JSON.toJSONString(accountR.getData()));
					clientSaveVO.setId(accountR.getData().getClientId());
				} else {
					log.error("客户ID：{}，创建真实账户失败：{}", clientEntity.getId(), JSON.toJSONString(accountR));
					throw new IllegalArgumentException("注册失败,请稍候再试");
				}
			} else {
				List<AccountGroupVO> realAgList = clientAccountGroup(clientEntity.getId(), false);// 真实
				if (!realAgList.isEmpty()) {
					AccountGroupVO realAg = realAgList.get(0);
					R<AccountEntity> accountR = accountClient.addAccount(new AccountCreateVO(clientEntity.getId(), realAg.getId(), realAg.getGroupName(), null));
					if (accountR.isSuccess() && accountR.getData() != null) {
						log.info("客户ID：{}，创建真实账户成功：{}", clientEntity.getId(), JSON.toJSONString(accountR.getData()));
						clientSaveVO.setId(accountR.getData().getClientId());
					} else {
						log.error("客户ID：{}，创建真实账户失败：{}", clientEntity.getId(), JSON.toJSONString(accountR));
						throw new IllegalArgumentException("注册失败,请稍候再试");
					}
				}
			}
			saveChannel(clientSaveVO);
			List<AccountGroupVO> simulateAgList = clientAccountGroup(clientEntity.getId(), true);// 模拟
			if (!simulateAgList.isEmpty()) {
				AccountGroupVO simulateAg = simulateAgList.get(0);
				R<AccountEntity> accountR = accountClient.addAccount(new AccountCreateVO(clientEntity.getId(), simulateAg.getId(), simulateAg.getGroupName(), null));
				if (accountR.isSuccess())
					log.info("客户ID：{}，创建模拟账户成功：{}", clientEntity.getId(), JSON.toJSONString(accountR.getData()));
				else log.error("客户ID：{}，创建模拟账户失败：{}", clientEntity.getId(), JSON.toJSONString(accountR));
			}
		} catch (Exception e) {
			log.error("客户用户新增异常 Exception: ", e);
			throw new IllegalArgumentException("注册失败,请稍候再试");
		}

		return uid;
	}

	private void saveChannel(ClientSaveVO clientSaveVO) {
		if (StringUtils.isEmpty(clientSaveVO.getChannelId()) || StringUtils.isEmpty(clientSaveVO.getChannelName())) {
			clientSaveVO.setChannelId(123456l);
			clientSaveVO.setChannelName("Google");
		}
		OperationChannelRelayion channelRelayion = new OperationChannelRelayion();
		channelRelayion.setChannelId(clientSaveVO.getChannelId());
		channelRelayion.setChannelName(clientSaveVO.getChannelName());
		channelRelayion.setClientId(clientSaveVO.getId());
		channelRelayion.setCreateTime(new Date());
		operationChannelRelayionMapper.insert(channelRelayion);
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientUpdateVO.id")
	public Boolean clientUpdate(ClientUpdateVO clientUpdateVO) {
		ClientEntity clientEntity = super.getById(clientUpdateVO.getId());

		// 验证账号、邮箱、手机号是否重复
		if (clientUpdateVO.getPhone() != null && !clientUpdateVO.getPhone().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientUpdateVO.getPhone(), clientEntity.getId()));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountPhoneList = listR.getData();
			Assert.isTrue(accountPhoneList.size() == 0, I18nUtil.language("crm.phone_used_already"));
		} else clientUpdateVO.setPhone(null);
		if (clientUpdateVO.getEmail() != null && !clientUpdateVO.getEmail().trim().equals("")) {
			R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientUpdateVO.getEmail(), clientEntity.getId()));
			Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
			List<String> accountEmailList = listR.getData();
			Assert.isTrue(accountEmailList.size() == 0, I18nUtil.language("crm.email_used_already"));
		} else clientUpdateVO.setEmail(null);

		// 保存客户
		BeanUtils.copyProperties(clientUpdateVO, clientEntity);
		boolean update = super.saveOrUpdate(clientEntity);

		if (update) {
			// 保存用户
			User user = new User();
			BeanUtils.copyProperties(clientUpdateVO, user);
			user.setPhoneAreaCode(clientUpdateVO.getPhoneAreaCode());
			R<Boolean> updateUserR = userClient.updateUser(user);
			Assert.isTrue(updateUserR.getCode() == 200 && updateUserR.getData(), updateUserR.getMsg());
		}
		return update;
	}

	@Override
	public Boolean clientDelete(String ids) {
		R<Boolean> booleanR = userClient.removeUser(ids);
		return booleanR.isSuccess() && booleanR.getData();
	}

	@Override
	public List<AccountGroupVO> clientAccountGroup(Boolean isSimulate) {
		User user = userClient.userInfoById(AuthUtil.getUserId()).getData();
		//代理邀请的普通用户只看到自己的账户组
		if (user.getUserType().intValue() == 5) {
			List<AccountGroupVO> accountGroupVOS = baseMapper.clientAccountGroupByUserType(AuthUtil.getUserId(), isSimulate);
			return accountGroupVOS;
		}
		return baseMapper.clientAccountGroup(AuthUtil.getUserId(), isSimulate);
	}

	@Override
	public List<AccountGroupVO> clientAccountGroup(Long clientId, Boolean isSimulate) {
		return baseMapper.clientAccountGroup(clientId, isSimulate);
	}

	@Override
	public IPage<ClientPageVO> selectClientPage(IPage<ClientPageVO> page, ClientSearchVO clientSearch) {
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		if (!StringUtils.isEmpty(clientSearch.getAccountGroupId())) {
			String[] accountGroupIds = clientSearch.getAccountGroupId().split(",");
			List<Long> accountGroupIdList = Arrays.stream(accountGroupIds).map(Long::valueOf).collect(Collectors.toList());
			clientSearch.setAccountGroupIdList(accountGroupIdList);
		}
		List<ClientPageVO> clientPageVOList = baseMapper.selectClientPage(page, clientSearch,
			userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null);
		return page.setRecords(clientPageVOList);
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientPhoneBindVO.phone")
	public Boolean bindPhone(ClientPhoneBindVO clientPhoneBindVO) {
		ClientUserVO clientUser = clientUser(AuthUtil.getUserId());
		String phone = clientUser.getUserInfo().getPhone();
		Assert.isTrue(phone == null || phone.trim().equals(""), I18nUtil.language("crm.already_bind_phone"));

		// 验证账号、邮箱、手机号是否重复
		R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientPhoneBindVO.getPhone(), null));
		Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
		List<String> accountList = listR.getData();
		Assert.isTrue(accountList.size() == 0, I18nUtil.language("crm.phone_used_already"));
		String dataKey = KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + clientPhoneBindVO.getPhone();
		Integer validateCode = (Integer) redisTemplate.opsForValue().get(dataKey);

		userService.checkPhoneValidateCode(clientPhoneBindVO.getPhoneCode(), validateCode);
		User user = new User();
		user.setId(AuthUtil.getUserId());
		user.setPhone(clientPhoneBindVO.getPhone());
		user.setPhoneAreaCode(clientPhoneBindVO.getPhoneAreaCode());
		R<Boolean> booleanR = userClient.updateUserInfo(user);

		return booleanR != null && booleanR.getData();
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientEmailBindVO.email")
	public Boolean bindEmail(ClientEmailBindVO clientEmailBindVO) {
		ClientUserVO clientUser = clientUser(AuthUtil.getUserId());
		String email = clientUser.getUserInfo().getEmail();
		Assert.isTrue(email == null || email.trim().equals(""), I18nUtil.language("crm.already_bind_email"));

		// 验证账号、邮箱、手机号是否重复
		R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientEmailBindVO.getEmail(), null));
		Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
		List<String> accountList = listR.getData();
		Assert.isTrue(accountList.size() == 0, I18nUtil.language("crm.email_used_already"));

		// 验证手机验证码 TODO 万能验证码

		Integer validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + clientEmailBindVO.getEmail());

		userService.checkEmailValidateCode(clientEmailBindVO.getEmailCode(), validateCode);

		User user = new User();
		user.setId(AuthUtil.getUserId());
		user.setEmail(clientEmailBindVO.getEmail());
		R<Boolean> booleanR = userClient.updateUserInfo(user);

		return booleanR != null && booleanR.getData();
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientPhoneEditVO.newPhone")
	public Boolean editPhone(ClientPhoneEditVO clientPhoneEditVO) {
		ClientUserVO clientUser = clientUser(AuthUtil.getUserId());
		String phone = clientUser.getUserInfo().getPhone();
		// 验证旧手机验证码 TODO 万能验证码
		Integer oldCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + phone);

		Assert.isTrue(clientPhoneEditVO.getOldPhoneCode().equals(oldCode) || ((!smsOpen) && clientPhoneEditVO.getOldPhoneCode().equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("crm.old_phone_verification_code_error"));
		Integer newCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + clientPhoneEditVO.getNewPhone());

		userService.checkPhoneValidateCode(clientPhoneEditVO.getNewPhoneCode(), newCode);

		// 验证账号、邮箱、手机号是否重复
		R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientPhoneEditVO.getNewPhone(), AuthUtil.getUserId()));
		Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
		List<String> accountList = listR.getData();
		Assert.isTrue(accountList.size() == 0, I18nUtil.language("crm.phone_used_already"));

		User user = new User();
		user.setId(AuthUtil.getUserId());
		user.setPhone(clientPhoneEditVO.getNewPhone());
		user.setPhoneAreaCode(clientPhoneEditVO.getPhoneAreaCode());
		// 更新登录账户
		R<String> paramValue = sysClient.getParamValue("trade.recharge");
		if (paramValue.isSuccess() && "PHONE".equalsIgnoreCase(paramValue.getData()))
			user.setAccount(clientPhoneEditVO.getNewPhone());

		R<Boolean> booleanR = userClient.updateUserInfo(user);
		return booleanR != null && booleanR.getData();
	}

	@Override
	@Transactional
	@RedisLock(value = RedisLockConstant.LOCK_CRM_USER, param = "#clientEmailEditVO.newEmail")
	public Boolean editEmail(ClientEmailEditVO clientEmailEditVO) {
		ClientUserVO clientUser = clientUser(AuthUtil.getUserId());
		String email = clientUser.getUserInfo().getEmail();
		// 验证旧手机验证码 TODO 万能验证码
		Integer oldCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + email);
		Assert.isTrue(clientEmailEditVO.getOldEmailCode().equals(oldCode) || ((!smsOpen) && clientEmailEditVO.getOldEmailCode().equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("crm.old_email_verification_code_error"));

		Integer newCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + clientEmailEditVO.getNewEmail());
		Assert.isTrue(clientEmailEditVO.getNewEmailCode().equals(newCode) || ((!smsOpen) && clientEmailEditVO.getNewEmailCode().equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("crm.new_email_verification_code_error"));

		// 验证账号、邮箱、手机号是否重复
		R<List<String>> listR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientEmailEditVO.getNewEmail(), AuthUtil.getUserId()));
		Assert.isTrue(listR.isSuccess(), I18nUtil.language("validate.not_null", "selectUserAccount"));
		List<String> accountList = listR.getData();
		Assert.isTrue(accountList.size() == 0, I18nUtil.language("crm.email_used_already"));

		User user = new User();
		user.setId(AuthUtil.getUserId());
		user.setEmail(clientEmailEditVO.getNewEmail());
		// 更新登录账户
		R<String> paramValue = sysClient.getParamValue("trade.recharge");
		if (paramValue.isSuccess() && "EMAIL".equalsIgnoreCase(paramValue.getData()))
			user.setAccount(clientEmailEditVO.getNewEmail());

		R<Boolean> booleanR = userClient.updateUserInfo(user);
		return booleanR != null && booleanR.getData();
	}

	@Override
	public ClientEntity getClientInfo(Long clientId) {
		return super.getById(clientId);
	}

	@Override
	public R<UserDetailVO> getUserDetailList(List<Long> userIdList) {
		QueryWrapper<KycAuthEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("client_id", userIdList);
		List<KycAuthEntity> authEntities = kycAuthService.getBaseMapper().selectList(queryWrapper);
		UserDetailVO userDetailVO = new UserDetailVO();
		userDetailVO.setKycAuthEntityList(authEntities);
		R<List<User>> r = userClient.userInfoByIdList(userIdList);
		userDetailVO.setUserList(r.getData());
		return R.data(userDetailVO);
	}

	@Override
	public Boolean getUserKycFlag(Long userId) {
		QueryWrapper<KycAuthEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("client_id", userId);
		List<KycAuthEntity> authEntities = kycAuthService.getBaseMapper().selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(authEntities) && authEntities.get(0).getStatus().equals("20")) {
			return Boolean.TRUE;
		}
		return Boolean.FALSE;
	}

}
