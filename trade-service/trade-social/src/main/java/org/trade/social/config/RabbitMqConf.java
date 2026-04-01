package org.trade.social.config;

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
	public Queue followCreateOrderQueue() {
		return new Queue(RabbitMqConstant.FOLLOW_CREATE_ORDER_QUEUE, true);
	}

	/**
	 * 成交记录
	 * @return
	 */
	@Bean
	public Queue followTradeRecordsQueue() {
		return new Queue(RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE, true);
	}

	/**
	 * 跟单止盈止损
	 * @return
	 */
	@Bean
	public Queue followStopProfitLossQueue() {
		return new Queue(RabbitMqConstant.FOLLOW_STOP_PROFIT_LOSS_QUEUE, true);
	}

	/**
	 * 注册跟单交换机
	 * @return
	 */
	@Bean
	public DirectExchange followExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.FOLLOW_EXCHANGE).build();
	}

	/**
	 * 绑定跟单交换机和创建订单队列
	 * @return
	 */
	@Bean
	public Binding followCreateOrderBinding() {
		return BindingBuilder.bind(followCreateOrderQueue()).to(followExchange()).with(RabbitMqConstant.FOLLOW_CREATE_ORDER_QUEUE);
	}

	/**
	 * 绑定跟单交换机和成交记录队列
	 * @return
	 */
	@Bean
	public Binding followTradeRecordsBinding() {
		return BindingBuilder.bind(followTradeRecordsQueue()).to(followExchange()).with(RabbitMqConstant.FOLLOW_TRADE_RECORDS_QUEUE);
	}

	/**
	 * 绑定跟单交换机和跟单止盈止损队列
	 * @return
	 */
	@Bean
	public Binding followStopProfitLossBinding() {
		return BindingBuilder.bind(followStopProfitLossQueue()).to(followExchange()).with(RabbitMqConstant.FOLLOW_STOP_PROFIT_LOSS_QUEUE);
	}

}
