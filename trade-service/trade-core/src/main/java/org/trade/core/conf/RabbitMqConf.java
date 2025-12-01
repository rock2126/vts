package org.trade.core.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置，主要是配置队列，如果提前存在该队列，可以省略本配置类
 *
 * @author yangkai.shen
 */
@Slf4j
@Configuration
public class RabbitMqConf {

	/**
	 * 创建订单直接模式队列
	 * 1. 配置队列
	 * 2. 队列名为 queue
	 * 3. true 表示: 持久化 (不填，默认为true,默认持久化)
	 * durable： 队列是否持久化。 队列默认是存放到内存中的，rabbitmq 重启则丢失，
	 * 若想重启之后还存在则队列要持久化，
	 * 保存到 Erlang 自带的 Mnesia 数据库中，当 rabbitmq 重启之后会读取该数据库
	 * @return
	 */
	@Bean
	public Queue coreCreateOrderQueue() {
		return new Queue(RabbitMqConstant.CORE_CREATE_ORDER_QUEUE, true);
	}

	/**
	 * 成交订单
	 * @return
	 */
	@Bean
	public Queue coreTradeOrderQueue() {
		return new Queue(RabbitMqConstant.CORE_TRADE_ORDER_QUEUE, true);
	}

	/**
	 * 注册交易交换机
	 * @return
	 */
	@Bean
	public DirectExchange tradeExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.TRADE_EXCHANGE).build();
	}

	/**
	 * 绑定交易交换机和创建订单队列
	 * @return
	 */
	@Bean
	public Binding coreCreateOrderBinding() {
		return BindingBuilder.bind(coreCreateOrderQueue()).to(tradeExchange()).with(RabbitMqConstant.CORE_CREATE_ORDER_QUEUE);
	}

	/**
	 * 绑定交易交换机和成交订单队列
	 * @return
	 */
	@Bean
	public Binding coreTradeOrderBinding() {
		return BindingBuilder.bind(coreTradeOrderQueue()).to(tradeExchange()).with(RabbitMqConstant.CORE_TRADE_ORDER_QUEUE);
	}

}
