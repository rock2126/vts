package org.springblade.plugin.message.rabbitmq.handler;

import org.springblade.plugin.message.rabbitmq.constant.RabbitMqMsgConstant;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TestSendMessageCron {

	@Autowired
	private RabbitTemplate rabbitTemplate;

//	@Scheduled(cron = "0/10 * * * * ? ")	// 从0秒开始，每隔1秒运行一次
	public void sendMessage(){
		rabbitTemplate.convertAndSend(RabbitMqMsgConstant.DIRECT_MODE_NOTICE_QUEUE, "Test");
	}

}
