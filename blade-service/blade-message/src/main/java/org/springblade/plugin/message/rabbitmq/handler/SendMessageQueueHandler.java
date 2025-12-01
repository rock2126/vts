package org.springblade.plugin.message.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.plugin.message.params.MessageParams;
import org.springblade.plugin.message.service.IMessageService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 发送消息队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.MESSAGE_SEND_MESSAGE_QUEUE)
@Component
public class SendMessageQueueHandler {

	@Autowired
	private IMessageService messageService;

	@RabbitHandler
	public void sendMessageHandlerManualAck(String messageParamsStr, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("发送消息队列，手动ACK，接收消息：{}", messageParamsStr);

			if (JSONObject.isValidObject(messageParamsStr)) {
				MessageParams messageParams = JSONObject.parseObject(messageParamsStr, MessageParams.class);
				if (messageParams != null) {
					boolean result = messageService.sendMessage(messageParams);
					log.info(result ? "发送消息成功！" : "发送消息失败!");
				}
			}

			// 通知 MQ 消息已被成功消费,可以ACK了
			channel.basicAck(deliveryTag, false);
		} catch (IOException e) {
			try {
				// 处理失败,重新压入MQ
				channel.basicRecover();
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}
	}
}
