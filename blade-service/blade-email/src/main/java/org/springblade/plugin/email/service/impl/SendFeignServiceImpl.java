package org.springblade.plugin.email.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Assert;
import freemarker.template.Template;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.model.StrategyRequest;
import org.springblade.plugin.email.model.TemplateRequest;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.utils.MailUtils;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 邮件发送服务 [Feign]
 */
@Service
public class SendFeignServiceImpl implements ISendFeignService {

	@Autowired
	private MailBuilder mailBuilder;
	@Autowired
	private IEmailOutboxService emailOutboxService;
	@Autowired
	private IEmailConfigService emailConfigService;
	@Autowired
	private IEmailTemplateService emailTemplateService;

	@Async
	@Override
	public Boolean sendTemplateEmail(TemplateEmailVO templateEmailVO) {
		Map<String, Object> templateModel = JSON.parseObject(templateEmailVO.getTemplateParam(), Map.class);
		// 查询邮箱配置信息 TODO 邮箱配置加缓存
		QueryWrapper<EmailConfig> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 2);
		queryWrapper.eq("tenant_id", "000000");
		queryWrapper.eq("is_deleted", 0);
		EmailConfig emailConfig = emailConfigService.getOne(queryWrapper);
		Assert.notNull(emailConfig, "没有配置邮箱信息");

		TemplateRequest templateRequest = new TemplateRequest();
		templateRequest.setTenantId("000000");
		templateRequest.setCode(templateEmailVO.getTemplateCode());
		templateRequest.setTemplateModel(templateModel);
		// 获取邮箱模版信息
		EmailTemplate emailTemplate = emailTemplateService.getTemplate(templateEmailVO.getTemplateCode(), templateEmailVO.getLanguage());

		MailUtils.validateTemplateParam(templateRequest);
		if (emailTemplate.getSendSwitch()) {
			String sendHtml = MailUtils.processTemplateContent(emailTemplate.getId().toString(), templateRequest.getTemplateModel());
			MailRequest mailRequest = MailRequest.builder().subject(emailTemplate.getName())
				.to(templateEmailVO.getToEmail())
				.htmlContent(sendHtml)
				.attaches(templateRequest.getAttaches())
				.multipartFiles(templateRequest.getMultipartFiles())
				.build();
			mailBuilder.getSenderService(emailConfig.getId()).sendMail(mailRequest);
			// 保存邮件发件箱
			emailOutboxService.saveEmailOutbox(mailRequest, emailConfig.getId());
		}
		return true;
	}


}
