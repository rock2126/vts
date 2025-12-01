package org.trade.core.serviceUtils.impl;


import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.serviceUtils.ISendEmailService;

/**
 * 发送邮件消息 服务实现类
 */
@Service
public class SendEmailServiceImpl implements ISendEmailService {

	@Autowired
	private RabbitTemplate rabbitTemplate;

}
