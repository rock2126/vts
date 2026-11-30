package org.trade.social.handler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.TradeType;
import org.trade.social.service.IApplicationService;

import java.io.IOException;

/**
 * 创建订单 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.FOLLOW_CREATE_ORDER_QUEUE)
@Component
public class CreateOrderQueueHandler {
	private static final Gson ORDER_JSON = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();

	@Autowired
	private IApplicationService applicationService;

	@RabbitHandler
	public void createOrderHandlerManualAck(String messageParams, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("创建订单队列，手动ACK，接收消息：{}", messageParams);
			OrdersEntity ordersEntity = ORDER_JSON.fromJson(messageParams, OrdersEntity.class);
			if (ordersEntity == null) {
				channel.basicAck(deliveryTag, false);
				return;
			}
			/*if (!OrderMode.LOCKED_POSITION.getCode().equals(ordersEntity.getMode().getCode())) {
				channel.basicAck(deliveryTag, false);
			}*/
			if (TradeType.IN.getCode().equals(ordersEntity.getInOut().getCode())) {
				applicationService.bagOrderHandler(ordersEntity);
			} else if (TradeType.OUT.getCode().equals(ordersEntity.getInOut().getCode())) {
				applicationService.outOrderHandler(ordersEntity);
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
