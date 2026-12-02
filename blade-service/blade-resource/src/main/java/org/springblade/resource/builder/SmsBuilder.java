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
package org.springblade.resource.builder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yomahub.liteflow.core.FlowExecutor;
import com.yomahub.liteflow.flow.LiteflowResponse;
import lombok.AllArgsConstructor;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.sms.SmsTemplate;
import org.springblade.core.sms.enums.SmsEnum;
import org.springblade.core.sms.enums.SmsStatusEnum;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.resource.entity.Sms;
import org.springblade.resource.rule.context.SmsContext;
import org.springblade.resource.service.ISmsService;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.springblade.core.cache.constant.CacheConstant.RESOURCE_CACHE;

/**
 * Sms短信服务统一构建类
 *
 * @author Chill
 */
@AllArgsConstructor
public class SmsBuilder {

	public static final String SMS_CODE = "sms:code:";
	public static final String SMS_PARAM_KEY = "code";

	private final SmsProperties smsProperties;
	private final ISmsService smsService;
	private final BladeRedis bladeRedis;
	private final FlowExecutor flowExecutor;

	private record CachedTemplate(Sms settings, SmsTemplate template) {}
	private final Map<String, CachedTemplate> templates = new ConcurrentHashMap<>();

	private String tenantId() {
		String id = AuthUtil.getTenantId();
		return StringUtil.isBlank(id) ? "000000" : id;
	}

	/**
	 * 获取template
	 *
	 * @return SmsTemplate
	 */
	public SmsTemplate template() {
		return template(StringPool.EMPTY);
	}

	/**
	 * 获取template
	 *
	 * @param code 资源编号
	 * @return SmsTemplate
	 */
	public SmsTemplate template(String code) {
		Sms sms = getSms(tenantId(), code);
		return template(sms);
	}

	/**
	 * 获取template
	 *
	 * @param sms
	 * @return SmsTemplate
	 */
	public SmsTemplate template(Sms sms) {
		String tenant = StringUtil.isBlank(sms.getTenantId()) ? tenantId() : sms.getTenantId();
		String key = tenant + ":" + sms.getId();
		return templates.compute(key, (ignored, cached) -> {
			if (cached != null && sms.equals(cached.settings())) {
				return cached;
			}
			SmsContext context = new SmsContext();
			context.setSms(sms);
			context.setBladeRedis(bladeRedis);
			LiteflowResponse response = flowExecutor.execute2Resp("smsChain", tenant, context);
			if (!response.isSuccess() || context.getSmsTemplate() == null) {
				throw new ServiceException("未获取到对应的短信配置");
			}
			return new CachedTemplate(sms, context.getSmsTemplate());
		}).template();
	}

	public SmsTemplate verificationTemplate(String tenant) {
		Sms sms = getConfiguredSms(StringUtil.isBlank(tenant) ? tenantId() : tenant, null);
		if (!Integer.valueOf(SmsEnum.ALI.getCategory()).equals(sms.getCategory())
			&& !Integer.valueOf(SmsEnum.TWILIO.getCategory()).equals(sms.getCategory())) {
			throw new ServiceException("请为此租户启用阿里云或 Twilio 验证码短信配置");
		}
		return template(sms);
	}

	/**
	 * 获取短信实体
	 *
	 * @param tenantId 租户ID
	 * @return Sms
	 */
	public Sms getSms(String tenantId, String code) {
		var request = WebUtil.getRequest();
		String smsCode = StringUtil.isBlank(code) && request != null ? request.getParameter(SMS_PARAM_KEY) : code;
		return getConfiguredSms(tenantId, smsCode);
	}

	private Sms getConfiguredSms(String tenantId, String smsCode) {
		String key = tenantId;
		LambdaQueryWrapper<Sms> lqw = Wrappers.<Sms>query().lambda().eq(Sms::getTenantId, tenantId);
		if (StringUtil.isNotBlank(smsCode)) {
			key = key.concat(StringPool.DASH).concat(smsCode);
			lqw.eq(Sms::getSmsCode, smsCode);
		} else {
			lqw.eq(Sms::getStatus, SmsStatusEnum.ENABLE.getNum());
		}
		Sms sms = CacheUtil.get(RESOURCE_CACHE, SMS_CODE, key, () -> {
			Sms s = smsService.getOne(lqw);
			// 若为空则调用默认配置
			if (s == null || s.getId() == null) {
				Sms defaultSms = new Sms();
				defaultSms.setId(0L);
				defaultSms.setTenantId(tenantId);
				defaultSms.setTemplateId(smsProperties.getTemplateId());
				defaultSms.setRegionId(smsProperties.getRegionId());
				SmsEnum provider = SmsEnum.of(smsProperties.getName());
				if (provider == null) {
					throw new ServiceException("请配置短信服务商");
				}
				defaultSms.setCategory(provider.getCategory());
				defaultSms.setAccessKey(smsProperties.getAccessKey());
				defaultSms.setSecretKey(smsProperties.getSecretKey());
				defaultSms.setSignName(smsProperties.getSignName());
				return defaultSms;
			} else {
				return s;
			}
		});
		if (sms == null || sms.getId() == null) {
			throw new ServiceException("未获取到对应的短信配置");
		} else {
			return sms;
		}
	}

}
