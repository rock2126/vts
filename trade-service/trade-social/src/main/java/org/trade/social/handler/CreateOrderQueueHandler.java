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
import org.trade.core.enums.OrderStatus;
import org.trade.social.service.IApplicationService;

import java.io.IOException;

/**
 * 创建订单 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.FOLLOW_CREATE_ORDER_QUEUE, ackMode = "MANUAL")
@Component
public class CreateOrderQueueHandler {
	private static final Gson ORDER_JSON = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").create();

	@Autowired
	private IApplicationService applicationService;

	@RabbitHandler
	public void createOrderHandlerManualAck(String messageParams, Message message, Channel channel) throws IOException {
		OrdersEntity order = ORDER_JSON.fromJson(messageParams, OrdersEntity.class);
		if (order != null) {
			TradeType direction = order.getInOut();
			if (direction == TradeType.IN) {
				applicationService.bagOrderHandler(order);
			} else if (direction == TradeType.OUT) {
				applicationService.outOrderHandler(order);
			} else if (direction == null && !(order.getStatus() == OrderStatus.CANCEL
				&& order.getTradingVolume() != null && order.getTradingVolume().signum() == 0)) {
				throw new IllegalArgumentException("Missing execution direction for follow order " + order.getId());
			}
		}
		channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
	}
}
