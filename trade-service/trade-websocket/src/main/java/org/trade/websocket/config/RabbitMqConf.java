package org.trade.websocket.config;

import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * WS服务 RabbitMQ 配置
 * 声明 wsSyncExchange 交换机和 queue.ws.trade-sync 队列
 */
@Configuration
public class RabbitMqConf {

	@Bean
	public Queue wsTradeSyncQueue() {
		return new Queue(RabbitMqConstant.WS_TRADE_SYNC_QUEUE, true);
	}

	@Bean
	public DirectExchange wsSyncExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.WS_SYNC_EXCHANGE).build();
	}

	@Bean
	public Binding wsTradeSyncBinding() {
		return BindingBuilder.bind(wsTradeSyncQueue()).to(wsSyncExchange()).with(RabbitMqConstant.WS_TRADE_SYNC_QUEUE);
	}
}
