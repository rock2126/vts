package org.trade.payment.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;


@Slf4j
@Configuration
public class RabbitMqConf {


	@Bean
	public TopicExchange mainExchange() {
		return new TopicExchange(RabbitMqConstant.MAIN_EXCHANGE, true, false);
	}

	@Bean
	public Queue mainQueue() {
		Map<String, Object> args = new HashMap<>();
		args.put("x-message-ttl", 30 * 60 * 1000); // 设置消息的 TTL 为 30 分钟
		args.put("x-dead-letter-exchange", RabbitMqConstant.DLX_EXCHANGE);
		args.put("x-dead-letter-routing-key", RabbitMqConstant.DLX_ROUTING_KEY); // 添加死信路由键
		return new Queue(RabbitMqConstant.MAIN_QUEUE, true, false, false, args);
	}

	@Bean
	public TopicExchange dlxExchange() {
		return new TopicExchange(RabbitMqConstant.DLX_EXCHANGE, true, false);
	}

	@Bean
	public Queue dlxQueue() {
		return new Queue(RabbitMqConstant.DLX_QUEUE, true);
	}

	@Bean
	public Binding bindingMain(Queue mainQueue, TopicExchange mainExchange) {
		return BindingBuilder.bind(mainQueue).to(mainExchange).with(RabbitMqConstant.ROUTING_KEY);
	}

	@Bean
	public Binding bindingDlx(Queue dlxQueue, TopicExchange dlxExchange) {
		return BindingBuilder.bind(dlxQueue).to(dlxExchange).with(RabbitMqConstant.DLX_ROUTING_KEY);
	}
}
