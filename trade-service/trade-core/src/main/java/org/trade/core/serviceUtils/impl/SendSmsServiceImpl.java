package org.trade.core.serviceUtils.impl;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.serviceUtils.ISendSmsService;

/**
 * 发送短信消息 服务实现类
 */
@Service
public class SendSmsServiceImpl implements ISendSmsService {

	@Autowired
	private RabbitTemplate rabbitTemplate;

}
