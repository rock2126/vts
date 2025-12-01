package org.springblade.plugin.email.feign;

import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.constant.EmailConstant;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 邮件接口类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@FeignClient(value = EmailConstant.APPLICATION_EMAIL_NAME)
public interface IEmailClient {

    String API_PREFIX = "/client";
    String RECEIVE_NAMES = API_PREFIX + "/receiver-names";
	String SENDER_BY_ID = API_PREFIX + "/sender-by-id";
	String SENDER_BY_TENANT_ID = API_PREFIX + "/sender-by-tenantId";
	String STRATEGY_BY_TENANT_ID = API_PREFIX + "/strategy-by-tenantId";
	String TEMPLATE_BY_ID = API_PREFIX + "/template-by-id";
	String RECEIVE_BY_IDS = API_PREFIX + "/receiver-by-ids";
	String UID_BY_MAIL_COF_ID = API_PREFIX + "/uid-by-mailCofId";

	String SEND_TEMPLATE_EMAIL = API_PREFIX + "/send-template-email";


    /**
     * 获接收人姓名
     *
     * @param receiveIds
     *            主键
     * @return
     */
    @GetMapping(RECEIVE_NAMES)
	R<List<String>> getReceiverNames(@RequestParam("receiveIds") String receiveIds);

	/**
	 * 根据租户Id获取邮件配置
	 *
	 * @param id
	 * @return
	 */
	@GetMapping(SENDER_BY_ID)
	R<EmailPlatFrom> getSenderById(@RequestParam("id") String id);

	/**
	 * 根据租户Id获取邮件配置
	 *
	 * @param tenantId 租户Id
	 * @return
	 */
	@GetMapping(SENDER_BY_TENANT_ID)
	R<EmailPlatFrom> getSenderConfig(@RequestParam("tenantId") String tenantId);

	/**
	 * 获取发送策略信息
	 *
	 * @param tenantId 租户Id
	 * @return
	 */
	@GetMapping(STRATEGY_BY_TENANT_ID)
	R<EmailStrategy> getStrategy(@RequestParam("tenantId") String tenantId, @RequestParam("code") String code);

	/**
	 * 获取模版内容信息
	 *
	 * @param id
	 * @return
	 */
	@GetMapping(TEMPLATE_BY_ID)
	R<EmailTemplate> getEmailTemplate(@RequestParam("id") Long id);

	/**
	 * 获取模版内容信息
	 *
	 * @param ids
	 * @return
	 */
	@GetMapping(RECEIVE_BY_IDS)
	R<List<EmailPlatAddress>> getReceiverByIds(@RequestParam("ids") String ids);


	/**
	 * 根据配置邮箱获取Uid
	 *
	 * @param mailCofId
	 * @return
	 */
	@GetMapping(UID_BY_MAIL_COF_ID)
	R<List<String>> getUidByMailCofId(@RequestParam("mailCofId") Long mailCofId);

	/**
	 * 发送模版邮件
	 * @param templateEmailVO
	 * @return
	 */
	@PostMapping(SEND_TEMPLATE_EMAIL)
	R<Boolean> sendTemplateEmail(@RequestBody TemplateEmailVO templateEmailVO);
}
