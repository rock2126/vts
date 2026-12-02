package org.trade.activity.mq;

import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.DepositParamVO;

@Component
@RequiredArgsConstructor
@RabbitListener(queues = RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE, ackMode = "AUTO")
public class FirstDepositActivityQueueHandler {
    private final IFirstDepositOrderService orders;

    @RabbitHandler
    public void accrue(String message) {
        var deposit = JSONObject.parseObject(message, DepositParamVO.class);
        if (!Boolean.TRUE.equals(orders.activityOrderHandler(deposit))) {
            throw new ImmediateRequeueAmqpException("首充入金额度尚未处理");
        }
    }
}
