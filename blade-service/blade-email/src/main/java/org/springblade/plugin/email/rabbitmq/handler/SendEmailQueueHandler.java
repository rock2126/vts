package org.springblade.plugin.email.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import lombok.RequiredArgsConstructor;

/**
 * 发送邮件队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, ackMode = "MANUAL")
@Component
@RequiredArgsConstructor
public class SendEmailQueueHandler {
	private final ISendFeignService sendFeignService;

	@RabbitHandler
	public void sendEmailHandlerManualAck(String payload, Message message, Channel channel) throws IOException {
		long tag = message.getMessageProperties().getDeliveryTag();
		try {
			TemplateEmailVO mail = JSONObject.parseObject(payload, TemplateEmailVO.class);
			if (mail == null) {
				throw new IllegalArgumentException("Missing email payload");
			}
			mail.setTemplateCode(normalizeTemplateCode(mail.getTemplateCode()));
			if (!Boolean.TRUE.equals(sendFeignService.sendTemplateEmail(mail))) {
				throw new IllegalStateException("Email template is disabled");
			}
		} catch (RuntimeException failure) {
			log.warn("Email submission failed ({})", failure.getClass().getSimpleName());
			channel.basicNack(tag, false, false);
			return;
		}
		channel.basicAck(tag, false);
	}

	private String normalizeTemplateCode(String code) {
		if ("code".equals(code)) {
			return "email-validate-code";
		}
		if ("register".equals(code)) {
			return "email-register-success";
		}
		return code;
	}
}
