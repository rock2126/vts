package org.springblade.plugin.email.api;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 公开接口 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("emailApi/public")
public class EmailPublicApiController {

	private final IEmailOutboxService emailOutboxService;
	private final IEmailConfigService emailConfigService;
	private final MailBuilder mailBuilder;
	private final BladeRedis bladeRedis;

	public static final String TMP_WEBSITE_CONSULT_IP = "tmp:website:consult:ip";

	/**
	 * 官网发送咨询邮件
	 */
	@GetMapping("/website/consult-email")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "官网发送咨询邮件", description = "传入")
	public R consult(@Parameter(description = "content", required = true) @NotNull(message = "请传入邮件发送内容") @RequestParam String content) {
		// IP 过滤 [同IP 3分钟内不能重复发送]
		String ip = WebUtil.getIP();
		Assert.notNull(ip, "没有获取到IP");
		Object obj = bladeRedis.get(TMP_WEBSITE_CONSULT_IP + "::" + ip);
		Assert.isNull(obj, "同IP 3分钟内不能重复发送");

		// 查询邮箱配置信息 TODO 邮箱配置加缓存
		QueryWrapper<EmailConfig> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 2);
		queryWrapper.eq("tenant_id", "000000");
		queryWrapper.eq("is_deleted", 0);
		EmailConfig emailConfig = emailConfigService.getOne(queryWrapper);
		Assert.isTrue(emailConfig != null || mailBuilder.isCloudflareConfigured(), "没有配置邮箱信息");
		// 发送邮件
		MailRequest mailRequest = MailRequest.builder().subject("官网客户咨询")
			.to("9772258@gmail.com")
			.textContent(content).build();
		Long emailConfigId = emailConfig == null ? null : emailConfig.getId();
		boolean send = mailBuilder.getSenderService(emailConfigId).sendMail(mailRequest);
		// 保存邮件发件箱
		emailOutboxService.saveEmailOutbox(mailRequest, emailConfigId);

		CacheUtil.put(TMP_WEBSITE_CONSULT_IP + "#180", "", ip, ip);
		return R.status(send);
	}
}
