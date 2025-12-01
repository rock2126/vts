package org.trade.activity.mq;

import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.log.logger.BladeLogger;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.DepositParamVO;

import javax.annotation.Resource;
import java.io.IOException;


@Slf4j
@RabbitListener(queues = RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE)
@Component
public class FirstDepositActivityQueueHandler {

	@Resource
	private IFirstDepositOrderService depositOrderService;

	@RabbitHandler
	public void sendHandlerManualAck(String param, Message message, Channel channel) {
		//  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
		final long deliveryTag = message.getMessageProperties().getDeliveryTag();
		try {
			log.info("充值入金活动,手动ACK，接收消息：{}", param);
			// 1. 校验用户是否已处理（幂等）
			// 2. 向用户账户添加赠金
			// 3. 更新赠金池余额
			DepositParamVO depositParamVO = JSONObject.parseObject(param, DepositParamVO.class);
			//查询活动是否开启
			//查询用户是否首金
			//查询用户是否是首金的24小时内继续入金，如果有，累加赠金池
			//首充账户必须和后面的一致，如果不是，不处理
			Boolean result = depositOrderService.activityOrderHandler(depositParamVO);
			// 通知 MQ消息已被成功消费,可以ACK了
			channel.basicAck(deliveryTag, !result);
		} catch (IOException e) {
			log.error("充值入金处理活动失败={}", e.getMessage());
		}
	}


}
