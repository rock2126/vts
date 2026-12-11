package org.trade.social.handler;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.trade.core.feign.IAccountClient;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.FollowerRecordEntity;
import org.trade.social.service.IFollowerRecordService;
import org.trade.social.service.IFollowerService;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 跟单止盈止损 处理器
 *
 * @author yangkai.shen
 */
@Slf4j
@RabbitListener(queues = RabbitMqConstant.FOLLOW_STOP_PROFIT_LOSS_QUEUE)
@Component
public class StopProfitLossQueueHandler {

    @Autowired
    private IFollowerService followerService;
    @Autowired
    private IAccountClient accountClient;

    @Autowired
    private IFollowerRecordService followerRecordService;

    @RabbitHandler
    public void stopProfitLossHandlerManualAck(String messageParams, Message message, Channel channel) {
        //  如果手动ACK,消息会被监听消费,但是消息在队列中依旧存在,如果 未配置 acknowledge-mode 默认是会在消费完毕后自动ACK掉
        final long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("跟单止盈止损队列，手动ACK，接收消息：{}", messageParams);
            Map<String, Object> map = JSON.parseObject(messageParams);
            Object accountId = map.get("accountId");
            FollowerEntity followerEntity = followerService.getOne(new QueryWrapper<FollowerEntity>()
                    .eq("trade_account_id", accountId).eq("status", "10"));
            if (followerEntity != null) {
                try {
                    followerService.autoClosePosition(followerEntity.getId());
                } catch (Exception ex) {
                    log.error("跟单止盈止损自动平仓失败 followerId={} err={}", followerEntity.getId(), ex.getMessage(), ex);
                }
                UpdateWrapper<FollowerEntity> updateWrapper = new UpdateWrapper<>();
                updateWrapper.set("status", FollowerStatusEnum.COMPLETED.getValue());
                updateWrapper.set("update_time", LocalDateTime.now());
                updateWrapper.set("end_time", LocalDateTime.now());
                updateWrapper.eq("id", followerEntity.getId());
                followerService.update(updateWrapper);
                accountClient.closeFollow(followerEntity.getTradeAccountId());

                followerRecordService.save(FollowerRecordEntity.init(followerService.getById(followerEntity.getId()), new BigDecimal(map.get("profit").toString())));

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
