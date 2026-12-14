package org.springblade.plugin.email.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.model.TemplateRequest;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.utils.MailUtils;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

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

	@Override
	public Boolean sendTemplateEmail(TemplateEmailVO templateEmailVO) {
		Map<String, Object> templateModel = JSON.parseObject(templateEmailVO.getTemplateParam(),
			new TypeReference<Map<String, Object>>() {});
		// 查询邮箱配置信息 TODO 邮箱配置加缓存
		QueryWrapper<EmailConfig> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 2);
		queryWrapper.eq("tenant_id", "000000");
		queryWrapper.eq("is_deleted", 0);
		EmailConfig emailConfig = emailConfigService.getOne(queryWrapper);
		if (emailConfig == null && !mailBuilder.isCloudflareConfigured()) {
			throw new IllegalStateException("没有配置邮箱信息");
		}

		TemplateRequest templateRequest = new TemplateRequest();
		templateRequest.setTenantId("000000");
		templateRequest.setCode(templateEmailVO.getTemplateCode());
		templateRequest.setTemplateModel(templateModel);
		MailUtils.validateTemplateParam(templateRequest);

		String language = templateEmailVO.getLanguage();
		if (language == null || language.isBlank()) {
			language = "en-US";
		}
		EmailTemplate emailTemplate = findTemplate(templateEmailVO.getTemplateCode(), language);
		MailRequest.MailRequestBuilder mailRequestBuilder = MailRequest.builder()
			.to(templateEmailVO.getToEmail())
			.attaches(templateRequest.getAttaches())
			.multipartFiles(templateRequest.getMultipartFiles());
		if (emailTemplate != null) {
			if (!Boolean.TRUE.equals(emailTemplate.getSendSwitch())) {
				return false;
			}
			mailRequestBuilder.subject(emailTemplate.getName())
				.htmlContent(MailUtils.processTemplateContent(emailTemplate.getId().toString(), templateRequest.getTemplateModel()));
		} else {
			String subject = MessagePushEnum.getDescriptionByCode(templateEmailVO.getTemplateCode());
			mailRequestBuilder.subject(subject == null ? templateEmailVO.getTemplateCode() : subject)
				.textContent(JSON.toJSONString(templateModel));
		}
		MailRequest mailRequest = mailRequestBuilder.build();
		Long emailConfigId = emailConfig == null ? null : emailConfig.getId();
		mailBuilder.getSenderService(emailConfigId).sendMail(mailRequest);
		if (emailConfigId != null) {
			emailOutboxService.saveEmailOutbox(mailRequest, emailConfigId);
		}
		return true;
	}

	private EmailTemplate findTemplate(String code, String language) {
		try {
			return emailTemplateService.getTemplate(code, language);
		} catch (RuntimeException ignored) {
			if ("en-US".equals(language)) {
				return null;
			}
			try {
				return emailTemplateService.getTemplate(code, "en-US");
			} catch (RuntimeException ignoredFallback) {
				return null;
			}
		}
	}

}
