package org.springblade.plugin.email.task;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailInbox;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.InitStatusEnum;
import org.springblade.plugin.email.model.MailConn;
import org.springblade.plugin.email.model.MailItem;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailInboxService;
import org.springblade.plugin.email.service.IReceiverService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;
import static org.springblade.plugin.email.constant.EmailConstant.UID_KEY;

/**
 * 定时初始化邮件列表
 * @author Ricky
 * @since 2021/5/18 17:39
 */
@Slf4j
@Component
@AllArgsConstructor
public class ProcessInitMailTask {

	private final MailBuilder mailBuilder;
	private final IEmailInboxService inboxService;
	private final IEmailConfigService configService;
	private final OssTemplate ossTemplate;

	/**
	 * 配置后初始化邮件列表
	 */
	@Scheduled(fixedDelay = 20000)
	public void initInboxTask() {
		log.info("initInboxTask begin ------------");
		process(Boolean.FALSE);
	}


	/**
	 * 读取未读邮件
	 */
	@Scheduled(fixedDelay = 20000)
	public void receivedUnreadTask() {
		log.info("receivedUnreadTask begin ------------");
		process(Boolean.TRUE);
	}

	@SneakyThrows
	private void process(boolean unRead){
		List<EmailConfig> emailConfigList = configService.list(	Wrappers.<EmailConfig>update().lambda()
			.eq(EmailConfig::getInitStatus, unRead ? InitStatusEnum.COMPLETED.getNum() : InitStatusEnum.HANDING.getNum())
			.eq(EmailConfig::getStatus, EnableStatusEnum.ENABLE.getNum()));
		for (EmailConfig emailConfig : emailConfigList){
			IReceiverService mailsService = mailBuilder.getReceiveService(emailConfig);
			MailConn mailConn = mailsService.initConn();
			List<String> existUidList = CacheUtil.get(EMAIL_CACHE, UID_KEY, emailConfig.getId(), () -> inboxService.getUidByMailCofId(emailConfig.getId()));
			if (Func.isEmpty(existUidList)){
				existUidList = new ArrayList<>();
			}
			List<MailItem> mailItems = mailsService.getAllMailItems(mailConn, existUidList, unRead);
			int size = mailItems.size();
			List<EmailInbox> emailInboxList = new ArrayList<>(size);
			log.info("mailItem size is ------------{}", JsonUtil.toJson(mailItems.size()));
			for (MailItem mailItem : mailItems){

				EmailInboxDTO mailInbox = mailsService.parseEmail(mailItem, ossTemplate);
				mailInbox.setTenantId(emailConfig.getTenantId());
				mailInbox.setCofMailId(emailConfig.getId());
				mailInbox.setCreateUser(emailConfig.getCreateUser());
				mailInbox.setCreateDept(emailConfig.getCreateDept());
				emailInboxList.add(mailInbox);
				existUidList.add(mailInbox.getUId());
			}
			CacheUtil.put(EMAIL_CACHE, UID_KEY, emailConfig.getId(), existUidList);
			inboxService.saveBatch(emailInboxList);

			if(!unRead){
				emailConfig.setInitStatus(InitStatusEnum.COMPLETED.getNum());
				configService.updateById(emailConfig);
			}
		}
	}
}
