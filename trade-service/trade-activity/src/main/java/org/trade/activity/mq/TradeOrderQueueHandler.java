package org.trade.activity.mq;

import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.ImmediateRequeueAmqpException;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.TradeRecordsMsgDTO;

@Component
@RequiredArgsConstructor
@RabbitListener(queues = RabbitMqConstant.TRADE_ORDER_ACTIVITY_QUEUE, ackMode = "AUTO")
public class TradeOrderQueueHandler {
    private final IFirstDepositOrderService orders;

    @RabbitHandler
    public void settle(String message) {
        var trade = JSONObject.parseObject(message, TradeRecordsMsgDTO.class);
        if (!Boolean.TRUE.equals(orders.tradeOrderHandler(trade))) {
            throw new ImmediateRequeueAmqpException("首充结算尚未完成");
        }
    }
}
