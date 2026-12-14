package org.springblade.plugin.email.rabbitmq.handler;

import com.alibaba.fastjson.JSON;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SendEmailQueueHandlerTest {

	@Test
	void delegatesTemplateEmailAndAcknowledgesMessage() throws Exception {
		ISendFeignService sender = mock(ISendFeignService.class);
		when(sender.sendTemplateEmail(any())).thenReturn(true);
		SendEmailQueueHandler handler = new SendEmailQueueHandler(sender);
		MessageProperties properties = new MessageProperties();
		properties.setDeliveryTag(12);
		Message message = new Message(new byte[0], properties);
		Channel channel = mock(Channel.class);

		handler.sendEmailHandlerManualAck(
			JSON.toJSONString(new TemplateEmailVO("test@example.com", "code", "{\"code\":123456}", "en-US")),
			message, channel);

		verify(sender).sendTemplateEmail(argThat(mail ->
			"email-validate-code".equals(mail.getTemplateCode())));
		verify(channel).basicAck(12, false);
	}
}
