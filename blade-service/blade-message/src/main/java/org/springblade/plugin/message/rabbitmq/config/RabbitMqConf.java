package org.springblade.plugin.message.rabbitmq.config;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.plugin.message.rabbitmq.constant.RabbitMqMsgConstant;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ配置，主要是配置队列，如果提前存在该队列，可以省略本配置类
 *
 * @author yangkai.shen
 */
@Slf4j
@Configuration
public class RabbitMqConf {

	/**
	 * 直接模式队列
	 * 1. 配置队列
	 * 2. 队列名为 queue
	 * 3. true 表示: 持久化 (不填，默认为true,默认持久化)
	 * durable： 队列是否持久化。 队列默认是存放到内存中的，rabbitmq 重启则丢失，
	 * 若想重启之后还存在则队列要持久化，
	 * 保存到 Erlang 自带的 Mnesia 数据库中，当 rabbitmq 重启之后会读取该数据库
	 *
	 * @return
	 */
	@Bean
	public Queue directNoticeQueue() {
		return new Queue(RabbitMqMsgConstant.DIRECT_MODE_NOTICE_QUEUE, true);
	}


	/**
	 * 发送消息
	 *
	 * @return
	 */
	@Bean
	public Queue sendMessageQueue() {
		return new Queue(RabbitMqConstant.MESSAGE_SEND_MESSAGE_QUEUE, true);
	}

	@Bean
	public Queue sendMqttQueue() {
		return new Queue(RabbitMqConstant.MESSAGE_SEND_MQTT_QUEUE, true);
	}

	@Bean
	public Queue sendTemplateQueue() {
		return new Queue(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, true);
	}

	/**
	 * 注册消息交换机
	 *
	 * @return
	 */
	@Bean
	public DirectExchange messageExchange() {
		return ExchangeBuilder.directExchange(RabbitMqConstant.MESSAGE_EXCHANGE).build();
	}

	/**
	 * 绑定消息交换机和发送消息队列
	 *
	 * @return
	 */
	@Bean
	public Binding sendMessageBinding() {
		return BindingBuilder.bind(sendMessageQueue()).to(messageExchange()).with(RabbitMqConstant.MESSAGE_SEND_MESSAGE_QUEUE);
	}

	@Bean
	public Binding sendMqttBinding() {
		return BindingBuilder.bind(sendMqttQueue()).to(messageExchange()).with(RabbitMqConstant.MESSAGE_SEND_MQTT_QUEUE);
	}

	@Bean
	public Binding sendTemplateBinding() {
		return BindingBuilder.bind(sendTemplateQueue()).to(messageExchange()).with(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE);
	}

}
