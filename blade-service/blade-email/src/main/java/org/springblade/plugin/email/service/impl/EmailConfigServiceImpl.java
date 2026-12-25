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
package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.InitStatusEnum;
import org.springblade.plugin.email.mapper.EmailConfigMapper;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.vo.EmailConfigVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 我的邮箱配置 服务实现类
 *
 * @author Ricky
 * @since 2021-05-12
 */
@Service
public class EmailConfigServiceImpl extends BaseServiceImpl<EmailConfigMapper, EmailConfig> implements IEmailConfigService {

	private static final String MAIL_TENANT_ENABLED_CONFIG = "config:tenant:enabled:";

	@Override
	public IPage<EmailConfigVO> selectEmailConfigPage(IPage<EmailConfigVO> page, EmailConfigVO emailConfig) {
		return page.setRecords(baseMapper.selectEmailConfigPage(page, emailConfig));
	}

	@Override
	public boolean submit(EmailConfig emailConfig) {
		return false;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean enable(Long id) {
		// 先禁用
		boolean temp1 = this.update(Wrappers.<EmailConfig>update().lambda().set(EmailConfig::getStatus, EnableStatusEnum.DISABLE.getNum())
			.set(EmailConfig::getInitStatus, InitStatusEnum.NOT_HANDING.getNum())
			.eq(EmailConfig::getCreateUser, AuthUtil.getUserId()));
		// 在启用
		boolean temp2 = this.update(
			Wrappers.<EmailConfig>update().lambda().set(EmailConfig::getStatus, EnableStatusEnum.ENABLE.getNum())
				.set(EmailConfig::getInitStatus, InitStatusEnum.HANDING.getNum())
				.eq(EmailConfig::getId, id));
		return temp1 && temp2;
	}

	@Override
	public boolean handleSync(Long id) {
		EmailConfig emailConfig = getById(id);
		//需要先启用配置再同步操作
		if (!Func.equals(emailConfig.getStatus(), EnableStatusEnum.ENABLE.getNum())){
			throw new ServiceException("请先启用该配置后再同步");
		}

		//需要先启用配置再同步操作
		if (Func.equals(emailConfig.getInitStatus(), InitStatusEnum.HANDING.getNum())){
			throw new ServiceException("该邮箱正在同步中，请稍后");
		}

		boolean temp1 = this.update(
			Wrappers.<EmailConfig>update().lambda().set(EmailConfig::getInitStatus, InitStatusEnum.HANDING.getNum())
				.eq(EmailConfig::getId, id));
		return temp1;
	}

	@Override
	public EmailConfig getEnabledConfig(String tenantId) {
		return CacheUtil.get(EMAIL_CACHE, MAIL_TENANT_ENABLED_CONFIG, tenantId, () -> {
			QueryWrapper<EmailConfig> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("status", EnableStatusEnum.ENABLE.getNum());
			queryWrapper.eq("tenant_id", tenantId);
			queryWrapper.eq("is_deleted", 0);
			queryWrapper.orderByDesc("id");
			queryWrapper.last("LIMIT 1");
			return this.getOne(queryWrapper, false);
		}, tenantId);
	}

}
