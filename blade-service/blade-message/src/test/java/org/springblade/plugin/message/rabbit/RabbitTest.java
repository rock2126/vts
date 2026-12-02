package org.springblade.plugin.message.rabbit;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.test.BladeBootTest;
import org.springblade.core.test.BladeSpringExtension;
import org.springblade.plugin.message.MessageApplication;
import org.springblade.plugin.message.enums.MessageGradeEnum;
import org.springblade.plugin.message.enums.MessageTypeEnum;
import org.springblade.plugin.message.params.MessageParams;
import org.springblade.plugin.message.rabbitmq.constant.RabbitMqMsgConstant;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@ExtendWith(BladeSpringExtension.class)
@EnabledIfSystemProperty(named = "vts.delivery.integration", matches = "true")
@SpringBootTest(classes = MessageApplication.class)
@BladeBootTest(appName = AppNameConstant.BLADE_MESSAGE, profile = "test", enableLoader = true)
public class RabbitTest {

	@Autowired
	private RabbitTemplate rabbitTemplate;

	/**
	 * 测试直接模式发送
	 */
	@Test
	public void sendDirect() {
		MessageParams messageParams = new MessageParams();
		messageParams.setTitle("订单测试");
		messageParams.setContent("【123456789987654321】订单成交成功，盈亏100");
		messageParams.setType(MessageTypeEnum.ORDER);
		messageParams.setGrade(MessageGradeEnum.SIGNIFICANT);
		messageParams.setReceiveUser(1123598821738675201L);
		rabbitTemplate.convertAndSend(RabbitMqMsgConstant.DIRECT_MODE_NOTICE_QUEUE, messageParams);
	}

}

