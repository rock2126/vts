package org.trade.core.mq;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.dto.BagOrderStopOutDTO;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.enums.OrderStatus;
import org.trade.core.service.IOrdersService;
import org.trade.core.serviceUtils.ISendMessageService;
import org.trade.core.vo.save.OrderCreateVO;

import java.io.IOException;

/**
 * 成交订单 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.CORE_TRADE_ORDER_QUEUE)
@Component
public class TradeOrderQueueHandler {

	@Autowired
	private IOrdersService ordersService;

	@RabbitHandler
	public void tradeOrderHandlerManualAck(String messageParams, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.warn("成交订单队列，手动ACK，接收消息：{}", messageParams);

			JSONObject tradeInfo = JSON.parseObject(messageParams);
			if (tradeInfo.containsKey("orderId")) {
				Long orderId = tradeInfo.getLong("orderId");
				JSONObject priceData = tradeInfo.containsKey("priceData") ? tradeInfo.getJSONObject("priceData") : null;
				OrdersEntity order = ordersService.getById(orderId);

				if (order != null && order.getStatus() == OrderStatus.ENTRUST) {
					try {
						ordersService.tradeOrderLock(orderId, order.getTradeAccountId(), priceData);
					} catch (Exception e) {
						log.error("成交订单队列异常 Exception: ", e);
						// 抛出异常记录成交失败；
						ordersService.orderCancelLock(order.getId(), order.getTradeAccountId(), OrderStatus.FAIL, null, e.getMessage());
					}
				}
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
