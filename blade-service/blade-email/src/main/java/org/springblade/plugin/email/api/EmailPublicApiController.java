package org.springblade.plugin.email.api;


import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;

/**
 * 公开接口 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@RequestMapping("emailApi/public")
public class EmailPublicApiController {

	private final IEmailOutboxService emailOutboxService;
	private final IEmailConfigService emailConfigService;
	private final MailBuilder mailBuilder;
	private final BladeRedis bladeRedis;
	private final String consultRecipient;

	public static final String TMP_WEBSITE_CONSULT_IP = "tmp:website:consult:ip";

	public EmailPublicApiController(
		IEmailOutboxService emailOutboxService,
		IEmailConfigService emailConfigService,
		MailBuilder mailBuilder,
		BladeRedis bladeRedis,
		@Value("${vts.email.consult-recipient:}") String consultRecipient) {
		this.emailOutboxService = emailOutboxService;
		this.emailConfigService = emailConfigService;
		this.mailBuilder = mailBuilder;
		this.bladeRedis = bladeRedis;
		this.consultRecipient = consultRecipient;
	}

	/**
	 * 官网发送咨询邮件
	 */
	@GetMapping("/website/consult-email")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "官网发送咨询邮件", description = "传入")
	public R consult(@Parameter(description = "content", required = true) @NotNull(message = "请传入邮件发送内容") @RequestParam String content) {
		String recipient = consultRecipient == null ? "" : consultRecipient.trim();
		if (recipient.isEmpty() || recipient.contains("\r") || recipient.contains("\n")) {
			throw new IllegalStateException("Consult email recipient is not configured (vts.email.consult-recipient)");
		}

		// IP 过滤 [同IP 3分钟内不能重复发送]
		String ip = WebUtil.getIP();
		Assert.notNull(ip, "没有获取到IP");
		Object obj = bladeRedis.get(TMP_WEBSITE_CONSULT_IP + "::" + ip);
		Assert.isNull(obj, "同IP 3分钟内不能重复发送");

		// 查询邮箱配置信息（走 EMAIL_CACHE 缓存）
		EmailConfig emailConfig = emailConfigService.getEnabledConfig("000000");
		Assert.isTrue(emailConfig != null || mailBuilder.isCloudflareConfigured(), "没有配置邮箱信息");
		// 发送邮件
		MailRequest mailRequest = MailRequest.builder().subject("官网客户咨询")
			.to(recipient)
			.textContent(content).build();
		Long emailConfigId = emailConfig == null ? null : emailConfig.getId();
		boolean send = mailBuilder.getSenderService(emailConfigId).sendMail(mailRequest);
		// 保存邮件发件箱
		emailOutboxService.saveEmailOutbox(mailRequest, emailConfigId);

		CacheUtil.put(TMP_WEBSITE_CONSULT_IP + "#180", "", ip, ip);
		return R.status(send);
	}
}
