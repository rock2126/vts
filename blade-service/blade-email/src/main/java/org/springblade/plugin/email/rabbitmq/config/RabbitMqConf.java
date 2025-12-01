package org.springblade.plugin.email.rabbitmq.config;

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
	 * 发送邮件
	 * @return
	 */
	@Bean
	public Queue sendEmailQueue() {
		return new Queue(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, true);
	}

	/**
	 * 注册邮件交换机
	 * @return
	 */
	@Bean
	public DirectExchange emailExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.EMAIL_EXCHANGE).build();
	}

	/**
	 * 绑定邮件交换机和发送邮件队列
	 * @return
	 */
	@Bean
	public Binding sendEmailBinding() {
		return BindingBuilder.bind(sendEmailQueue()).to(emailExchange()).with(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE);
	}

}
