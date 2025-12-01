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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.mapper.EmailOutboxMapper;
import org.springblade.plugin.email.model.ComAttach;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.utils.MailUtils;
import org.springblade.plugin.email.vo.EmailOutboxVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 发件箱 服务实现类
 *
 * @author Ricky
 * @since 2021-05-12
 */
@Service
@AllArgsConstructor
public class EmailOutboxServiceImpl extends BaseServiceImpl<EmailOutboxMapper, EmailOutbox> implements IEmailOutboxService {

	private final MailBuilder mailBuilder;

	@Override
	public IPage<EmailOutboxVO> selectEmailOutboxPage(IPage<EmailOutboxVO> page, EmailOutboxVO emailOutbox) {
		return page.setRecords(baseMapper.selectEmailOutboxPage(page, emailOutbox));
	}

	@Override
	public IPage<EmailOutbox> getEmailOutboxPage(Query query, EmailOutbox emailOutbox) {
		Long userId = AuthUtil.getUserId();
		IPage<EmailOutbox> pages = baseMapper.selectPage(Condition.getPage(query.setDescs("create_time")),
			Condition.getQueryWrapper(emailOutbox)
				.lambda()
//				.eq(EmailOutbox::getCreateUser, userId)
				.eq(EmailOutbox::getCofMailId, mailBuilder.getUserConfig().getId())
		);
		return pages;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean submitAndSend(EmailOutbox emailOutbox) {
		List<ComAttach> attaches = JsonUtil.readList(emailOutbox.getAttachInfo(), ComAttach.class);
		MailRequest mailRequest = MailRequest.builder().subject(emailOutbox.getSubject())
			.to(emailOutbox.getToUser())
			.cc(emailOutbox.getCcUser())
			.htmlContent(emailOutbox.getContent())
			.attaches(attaches).build();
		mailBuilder.getSenderService().sendMail(mailRequest);
		emailOutbox.setCofMailId(mailBuilder.getUserConfig().getId());
		emailOutbox.setToUser(MailUtils.processComAddress(emailOutbox.getToUser()));
		emailOutbox.setCcUser(MailUtils.processComAddress(emailOutbox.getCcUser()));
		return saveOrUpdate(emailOutbox);
	}

	@Override
	public boolean sendMsg(Long id, String toUser) {
		MailRequest mailRequest = MailRequest.builder().subject("测试主题")
			.to(toUser)
			.textContent("测试内容").build();
		return mailBuilder.getSenderService(id).sendMail(mailRequest);
	}

	@Override
	public boolean saveEmailOutbox(MailRequest mailRequest, Long cofMailId) {
		// 保存发送信息
		EmailOutbox emailOutbox = new EmailOutbox();
		emailOutbox.setTenantId("000000");
		emailOutbox.setCofMailId(cofMailId);
		emailOutbox.setSubject(mailRequest.getSubject());
//		emailOutbox.setFromUser(MailUtils.processComAddress(mailRequest.getFrom()));
		emailOutbox.setToUser(MailUtils.processComAddress(mailRequest.getTo()));
		emailOutbox.setCcUser(MailUtils.processComAddress(mailRequest.getCc()));
		emailOutbox.setBccUser(MailUtils.processComAddress(mailRequest.getBcc()));
		emailOutbox.setContent(mailRequest.getHtmlContent());
		emailOutbox.setAttachInfo(null);

		return super.saveOrUpdate(emailOutbox);
	}

}
