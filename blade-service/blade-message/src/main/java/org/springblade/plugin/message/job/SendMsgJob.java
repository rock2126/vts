package org.springblade.plugin.message.job;

import lombok.extern.slf4j.Slf4j;
import org.springblade.plugin.message.service.IMessageSendRecordsService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class SendMsgJob {

	@Resource
	private IMessageSendRecordsService messageSendRecordsService;

	/**
	 * 发送站内信
	 */
	@Scheduled(cron = "0/5 * * * * ? ")
	public void sendMessage() {
		messageSendRecordsService.sendMessage();
	}


}
