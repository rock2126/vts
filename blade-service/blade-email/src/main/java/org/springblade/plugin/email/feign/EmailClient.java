package org.springblade.plugin.email.feign;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.service.*;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 邮件feign服务
 *
 * @author Ricky
 * @since 2020-02-24
 */
@RestController
@AllArgsConstructor
public class EmailClient implements IEmailClient {

	private final IEmailPlatAddressService receiverService;
	private final IEmailPlatFromService senderService;
	private final IEmailStrategyService strategyService;
	private final IEmailTemplateService templateService;
	private final IEmailInboxService inboxService;
	private final ISendFeignService sendFeignService;

	@Override
	@GetMapping(RECEIVE_NAMES)
	@ApiOperation(value = "获接收人姓名", notes = "传入")
	public R<List<String>> getReceiverNames(String receiveIds) {
		return R.data(receiverService.getReceiverNames(receiveIds));
	}

	@Override
	public R<EmailPlatFrom> getSenderById(String id) {
		return R.data(senderService.getById(id));
	}

	@Override
	@GetMapping(SENDER_BY_TENANT_ID)
	@ApiOperation(value = "根据租户Id获取邮件配置", notes = "传入")
	public R<EmailPlatFrom> getSenderConfig(String tenantId) {
		return R.data(senderService.getOne(Wrappers.<EmailPlatFrom>query().lambda()
			.eq(EmailPlatFrom::getTenantId, tenantId)
			.eq(EmailPlatFrom::getStatus, EnableStatusEnum.ENABLE.getNum())));
	}

	@Override
	public R<EmailStrategy> getStrategy(String tenantId, String code) {
		return R.data(strategyService.getOne(Wrappers.<EmailStrategy>query().lambda()
			.eq(EmailStrategy::getTenantId, tenantId)
			.eq(EmailStrategy::getCode, code)));
	}

	@Override
	public R<EmailTemplate> getEmailTemplate(Long id) {
		return R.data(templateService.getById(id));
	}

	@Override
	public R<List<EmailPlatAddress>> getReceiverByIds(String ids) {
		return R.data(receiverService.getReceiverByIds(ids));
	}

	@Override
	@GetMapping(UID_BY_MAIL_COF_ID)
	@ApiOperation(value = "根据配置邮箱获取Uid", notes = "传入")
	public R<List<String>> getUidByMailCofId(Long mailCofId) {
		return R.data(inboxService.getUidByMailCofId(mailCofId));
	}

	/**
	 * 发送模版邮件
	 * @param templateEmailVO
	 * @return
	 */
	@PostMapping(SEND_TEMPLATE_EMAIL)
	public R<Boolean> sendTemplateEmail(@RequestBody TemplateEmailVO templateEmailVO) {
		sendFeignService.sendTemplateEmail(templateEmailVO);
		return R.status(true);
	}
}
