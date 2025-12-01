package org.springblade.plugin.email.task;

import lombok.extern.slf4j.Slf4j;
import org.springblade.plugin.email.service.IEmailSendRecordsService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class SendMsgJob {

	@Resource
	private IEmailSendRecordsService emailSendRecordsService;

	/**
	 * 发送站内信
	 */
	@Scheduled(cron = "0/5 * * * * ? ")
	public void sendMessage() {
		emailSendRecordsService.sendMessage();
	}


}
