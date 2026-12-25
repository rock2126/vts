package org.trade.core.mq;

import com.alibaba.fastjson2.JSON;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.tool.api.R;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.dto.BagOrderStopOutDTO;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.OrderType;
import org.trade.core.feign.IOrdersClient;
import org.trade.core.service.IOrdersService;
import org.trade.core.vo.save.OrderCreateVO;

import java.io.IOException;

/**
 * 创建订单 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.CORE_CREATE_ORDER_QUEUE)
@Component
public class CreateOrderQueueHandler {

	@Autowired
	private IOrdersService ordersService;

	@RabbitHandler
	public void createOrderHandlerManualAck(String messageParams, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.warn("创建订单队列，手动ACK，接收消息：{}", messageParams);

			OrderCreateVO orderCreate = JSON.parseObject(messageParams, OrderCreateVO.class);
			try {
				OrdersEntity order = orderCreate.getType() == OrderType.MARKET_ORDER ? ordersService.marketOrderLock(orderCreate) : ordersService.limitOrderLock(orderCreate);
				if (order != null) {
					log.info("创建订单队列执行成功，orderId={}, tradeAccountId={}, symbol={}", order.getId(), order.getTradeAccountId(), order.getSymbol());
				}
			} catch (Exception e) {
				// 抛出异常打印创建失败；
				log.error("创建订单队列异常 Exception: ", e);
			}

			// 通知 MQ 消息已被成功消费,可以ACK了
			channel.basicAck(deliveryTag, false);
		} catch (IOException e) {
			log.error("异常 Exception: ", e);
			try {
				// 处理失败,重新压入MQ
				channel.basicRecover();
			} catch (IOException e1) {
				log.error("异常 Exception: ", e1);
			}
		}
	}
}
