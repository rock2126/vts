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
package org.springblade.plugin.email.feign;

import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feign失败配置
 *
 * @author Chill
 */
@Component
public class IEmailClientFallback implements IEmailClient {

	@Override
	public R<List<String>> getReceiverNames(String receiveIds) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<EmailPlatFrom> getSenderById(String id) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<EmailPlatFrom> getSenderConfig(String tenantId) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<EmailStrategy> getStrategy(String tenantId, String code) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<EmailTemplate> getEmailTemplate(Long id) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<List<EmailPlatAddress>> getReceiverByIds(String ids) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<List<String>> getUidByMailCofId(Long mailCofId) {
		return R.fail("获取数据失败");
	}

	@Override
	public R<Boolean> sendTemplateEmail(TemplateEmailVO templateEmailVO) {
		return R.fail("获取数据失败");
	}
}
