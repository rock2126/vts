package org.trade.activity.mq;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.TradeRecordsMsgDTO;

import javax.annotation.Resource;
import java.io.IOException;


@Slf4j
@RabbitListener(queues = RabbitMqConstant.TRADE_ORDER_ACTIVITY_QUEUE)
@Component
public class TradeOrderQueueHandler {

	@Resource
	private IFirstDepositOrderService depositOrderService;

	@SneakyThrows
	@RabbitHandler
	public void sendHandlerManualAck(String param, Message message, Channel channel) {
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("交易订单平仓-首充入金活动佣金结算,手动ACK，接收消息：{}", param);
			TradeRecordsMsgDTO tradeRecordsMsgDTO = JSONObject.parseObject(param, TradeRecordsMsgDTO.class);
			Boolean result = depositOrderService.tradeOrderHandler(tradeRecordsMsgDTO);
			channel.basicAck(deliveryTag, !result);
		} catch (IOException e) {
			log.error("交易订单平仓-首充入金活动佣金结算失败={}", e.getMessage());
			channel.basicAck(deliveryTag, false);
		}
	}


}
