package org.trade.activity.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Slf4j
@Configuration
public class RabbitMqConf {

	/**
	 * 发送
	 * @return
	 */
	@Bean
	public Queue sendFirstDepoistActivityQueue() {
		return new Queue(RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE, true);
	}

	/**
	 * 注册交换机
	 * @return
	 */
	@Bean
	public DirectExchange firstDepsoitActivityExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.FIRST_DEPSOIT_ACTIVITY_EXCHANGE).build();
	}

	/**
	 * 绑定交换机和发送队列
	 * @return
	 */
	@Bean
	public Binding sendFirstDepoistActivityBinding() {
		return BindingBuilder.bind(sendFirstDepoistActivityQueue()).to(firstDepsoitActivityExchange()).with(RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE);
	}


	/**
	 * 发送
	 * @return
	 */
	@Bean
	public Queue sendTradeOrderActivityQueue() {
		return new Queue(RabbitMqConstant.TRADE_ORDER_ACTIVITY_QUEUE, true);
	}

	/**
	 * 注册交换机
	 * @return
	 */
	@Bean
	public DirectExchange tradeOrderActivityExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.TRADE_ORDER_ACTIVITY_EXCHANGE).build();
	}

	/**
	 * 绑定交换机和发送队列
	 * @return
	 */
	@Bean
	public Binding sendTradeOrderActivityBinding() {
		return BindingBuilder.bind(sendTradeOrderActivityQueue()).to(tradeOrderActivityExchange()).with(RabbitMqConstant.TRADE_ORDER_ACTIVITY_QUEUE);
	}


}
