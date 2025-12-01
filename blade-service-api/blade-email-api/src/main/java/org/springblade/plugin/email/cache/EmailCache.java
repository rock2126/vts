package org.springblade.plugin.email.cache;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.plugin.email.entity.EmailPlatAddress;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.feign.IEmailClient;

import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;
import static org.springblade.plugin.email.constant.EmailConstant.UID_KEY;

/**
 * 邮件缓存
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Slf4j
public class EmailCache {

    private static final String RECEIVER_CACHE_ID = "receiver:id:";
	private static final String SENDER_ID = "sender:id:";
	private static final String SENDER_TENANT_ID = "sender:tenantId:";
	private static final String STRATEGY_CODE = "strategy:code:";
	private static final String TEMPLATE_ID = "template:id:";



    private static IEmailClient emailClient;

    private static IEmailClient getEmailClient() {
        if (emailClient == null) {
            emailClient = SpringUtil.getBean(IEmailClient.class);
        }
        return emailClient;
    }

	/**
	 * 根据Id获取平台发件人配置
	 *
	 * @param id
	 * @return EmailPlatFrom
	 */
	public static EmailPlatFrom getSenderById(String id){
		return CacheUtil.get(EMAIL_CACHE, SENDER_ID, id, () -> {
			R<EmailPlatFrom> result = getEmailClient().getSenderById(id);
			return result.getData();
		});
	}

	/**
	 * 根据租户Id获取平台发件人配置
	 *
	 * @param tenantId 租户Id
	 * @return EmailSenderConfig
	 */
	public static EmailPlatFrom getSenderConfig(String tenantId){
		return CacheUtil.get(EMAIL_CACHE, SENDER_TENANT_ID, tenantId, () -> {
			R<EmailPlatFrom> result = getEmailClient().getSenderConfig(tenantId);
			return result.getData();
		});
	}

    /**
     * 获取接收人姓名集合
     *
     * @param receiveIds 主键集合
     * @return 部门名
     */
    public static List<String> getReceiverNames(String receiveIds) {
        return CacheUtil.get(EMAIL_CACHE, RECEIVER_CACHE_ID, receiveIds, () -> {
            R<List<String>> result = getEmailClient().getReceiverNames(receiveIds);
            return result.getData();
        });
    }

	/**
	 * 获取发送策略信息
	 *
	 * @param tenantId 租户Id
	 * @return
	 */
	public static EmailStrategy getStrategy(String tenantId, String code) {
		return CacheUtil.get(EMAIL_CACHE, STRATEGY_CODE, code, () -> {
			R<EmailStrategy> result = getEmailClient().getStrategy(tenantId,code);
			return result.getData();
		});
	}

	/**
	 * 获取模版内容信息
	 *
	 * @param id
	 * @return
	 */
	public static EmailTemplate getEmailTemplate(Long id) {
		return CacheUtil.get(EMAIL_CACHE, TEMPLATE_ID, id, () -> {
			R<EmailTemplate> result = getEmailClient().getEmailTemplate(id);
			return result.getData();
		});
	}

	/**
	 * 根据Id获取收件人信息
	 *
	 * @param ids
	 * @return
	 */
	public static List<EmailPlatAddress> getReceiverByIds(String ids){
		return CacheUtil.get(EMAIL_CACHE, TEMPLATE_ID, ids, () -> {
			R<List<EmailPlatAddress>> result = getEmailClient().getReceiverByIds(ids);
			return result.getData();
		});
	}

	public static List<String> getUidByMailCofId(Long mailCofId){
		return CacheUtil.get(EMAIL_CACHE, UID_KEY, mailCofId, () -> {
			R<List<String>> result = getEmailClient().getUidByMailCofId(mailCofId);
			log.info("getUidByMailCofId result is =========={}", JsonUtil.toJson(result.getData()));
			return result.getData();
		});
	}
}
