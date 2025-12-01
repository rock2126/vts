package org.springblade.resource.rabbitmq.config;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 配置，主要是配置队列，如果提前存在该队列，可以省略本配置类
 *
 * @author yangkai.shen
 */
@Slf4j
@Configuration
public class RabbitMqConf {

	/**
	 * 发送SMS短信
	 * @return
	 */
	@Bean
	public Queue sendSmsQueue() {
		return new Queue(RabbitMqConstant.SMS_SEND_SMS_QUEUE, true);
	}

	/**
	 * 注册SMS短信交换机
	 * @return
	 */
	@Bean
	public DirectExchange smsExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.SMS_EXCHANGE).build();
	}

	/**
	 * 绑定SMS短信交换机和发送SMS短信队列
	 * @return
	 */
	@Bean
	public Binding sendEmailBinding() {
		return BindingBuilder.bind(sendSmsQueue()).to(smsExchange()).with(RabbitMqConstant.SMS_SEND_SMS_QUEUE);
	}

}
