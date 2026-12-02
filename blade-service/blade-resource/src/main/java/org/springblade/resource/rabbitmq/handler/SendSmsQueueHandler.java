package org.springblade.resource.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.resource.service.ISendSmsService;
import org.springblade.resource.vo.TemplateSmsVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 发送SMS短信队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.SMS_SEND_SMS_QUEUE, ackMode = "MANUAL")
@Component
public class SendSmsQueueHandler {

	@Autowired
	private ISendSmsService sendSmsService;

	@RabbitHandler
	public void sendSmsHandlerManualAck(String payload, Message message, Channel channel) throws IOException {
		long tag = message.getMessageProperties().getDeliveryTag();
		try {
			TemplateSmsVO sms = JSONObject.parseObject(payload, TemplateSmsVO.class);
			if (sms == null || !"sms-validate-code".equals(sms.getTemplateCode())) {
				throw new IllegalArgumentException("Unknown SMS template");
			}
			JSONObject params = JSONObject.parseObject(sms.getTemplateParam());
			if (!sendSmsService.sendVerificationCode(params.getString("code"), params.getString("nationCode"), params.getString("phone"), params.getString("tenantId"))) {
				throw new IllegalStateException("SMS provider did not accept verification request");
			}
		} catch (RuntimeException failure) {
			log.warn("SMS submission failed ({})", failure.getClass().getSimpleName());
			channel.basicNack(tag, false, false);
			return;
		}
		channel.basicAck(tag, false);
	}
}
