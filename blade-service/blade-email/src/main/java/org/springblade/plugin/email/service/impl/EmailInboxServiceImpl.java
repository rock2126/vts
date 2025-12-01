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

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailInbox;
import org.springblade.plugin.email.mapper.EmailInboxMapper;
import org.springblade.plugin.email.service.IEmailInboxService;
import org.springblade.plugin.email.vo.EmailInboxVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 收件箱 服务实现类
 *
 * @author Ricky
 * @since 2021-05-12
 */
@Service
@AllArgsConstructor
public class EmailInboxServiceImpl extends BaseServiceImpl<EmailInboxMapper, EmailInbox> implements IEmailInboxService {

	private final MailBuilder mailBuilder;

	@Override
	public IPage<EmailInboxVO> selectEmailInboxPage(IPage<EmailInboxVO> page, EmailInboxVO emailInbox) {
		return page.setRecords(baseMapper.selectEmailInboxPage(page, emailInbox));
	}

	@Override
	public IPage<EmailInbox> getEmailInboxPage(Query query, EmailInbox emailInbox) {
		Long userId = AuthUtil.getUserId();
		EmailConfig mailConfig = mailBuilder.getUserConfig(AuthUtil.getTenantId(), userId);
		IPage<EmailInbox> pages = baseMapper.selectPage(Condition.getPage(query.setDescs("send_time")),
			Condition.getQueryWrapper(emailInbox).lambda()
				.eq(EmailInbox::getCreateUser, userId)
				.eq(EmailInbox::getCofMailId, mailConfig.getId()));
		return pages;
	}

	@Override
	public List<String> getUidByMailCofId(Long mailCofId) {
		List<String> dataList = baseMapper.getUidByMailCofId(mailCofId);
		return dataList;
	}
}
