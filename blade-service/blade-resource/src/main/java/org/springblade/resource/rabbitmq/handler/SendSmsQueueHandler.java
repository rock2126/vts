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
@RabbitListener(queues = RabbitMqConstant.SMS_SEND_SMS_QUEUE)
@Component
public class SendSmsQueueHandler {

	@Autowired
	private ISendSmsService sendSmsService;

	@RabbitHandler
	public void sendSmsHandlerManualAck(String smsParamsStr, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {

			if (JSONObject.isValidObject(smsParamsStr)) {
				TemplateSmsVO templateSms = JSONObject.parseObject(smsParamsStr, TemplateSmsVO.class);
				if (templateSms != null) {
					if ("sms-validate-code".equals(templateSms.getTemplateCode())) {
						JSONObject paramJson = JSONObject.parseObject(templateSms.getTemplateParam());
						sendSmsService.sendTencentValidate(paramJson.getString("code"), paramJson.getString("nationCode"), paramJson.getString("phone"));
					}
				}
			}
		} catch (Exception e) {
			log.error("发送短信失败={}",e);
			// 处理失败,重新压入MQ	channel.basicRecover();
		}finally {
			// 通知 MQ 消息已被成功消费,可以ACK了
			try {
				channel.basicAck(deliveryTag, false);
			} catch (IOException e) {
				log.error("发送短信失败={}",e);
				throw new RuntimeException(e);
			}
		}
	}
}
