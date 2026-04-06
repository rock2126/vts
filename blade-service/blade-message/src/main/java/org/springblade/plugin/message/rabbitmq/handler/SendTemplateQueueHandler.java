package org.springblade.plugin.message.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.plugin.message.service.IMessageService;
import org.springblade.plugin.message.service.ISendMessageService;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 发送模版消息队列 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE)
@Component
public class SendTemplateQueueHandler {

	@Autowired
	private IMessageService messageService;
	@Autowired
	private ISendMessageService sendMessageService;

	@RabbitHandler
	public void sendTemplateHandlerManualAck(String templateMessageStr, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("发送模版消息队列，手动ACK，接收消息：{}", templateMessageStr);

			if (JSONObject.isValidObject(templateMessageStr)) {
				TemplateMessageVO templateMessageVO = JSONObject.parseObject(templateMessageStr, TemplateMessageVO.class);
				if (templateMessageVO != null) {
					sendMessageService.sendTemplateMsg(templateMessageVO);
				}
			}
			// 通知 MQ 消息已被成功消费,可以ACK了
			channel.basicAck(deliveryTag, false);
		} catch (Exception e) {
			log.error("发送模版消息失败，重新入队重试: {}", templateMessageStr, e);
			try {
				// 处理失败,重新压入MQ
				channel.basicRecover();
			} catch (IOException e1) {
				e1.printStackTrace();
			}
		}
	}
}
