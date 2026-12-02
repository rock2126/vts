package org.springblade.plugin.email.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springblade.plugin.email.rabbitmq.handler.SendEmailQueueHandler;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CloudflareVerificationEmailTest {
	@Test
	void queueAcknowledgesAcceptanceAndRejectsSuppression() throws Exception {
		var json = new ObjectMapper();
		var builder = RestClient.builder();
		var server = MockRestServiceServer.bindTo(builder).build();
		String account = "a".repeat(32);
		var sender = new CloudflareVerificationEmail(builder.build(), json, account, "mock-token", "sender@example.com");
		var handler = new SendEmailQueueHandler(Optional.of(sender));
		var mail = new TemplateEmailVO("test@example.com", "code", "{\"code\":123456}", "en");
		var props = new MessageProperties();
		props.setDeliveryTag(12);
		var delivery = new Message(new byte[0], props);
		Channel channel = mock(Channel.class);
		server.expect(request -> {
			assertEquals("https://api.cloudflare.com/client/v4/accounts/" + account + "/email/sending/send", request.getURI().toString());
			assertEquals("Bearer mock-token", request.getHeaders().getFirst("Authorization"));
			byte[] body = ((MockClientHttpRequest) request).getBodyAsBytes();
			assertEquals(body.length, request.getHeaders().getContentLength());
			var payload = json.readTree(body);
			assertEquals("test@example.com", payload.path("to").asText());
			assertEquals("sender@example.com", payload.path("from").asText());
			assertTrue(payload.path("text").asText().contains("123456"));
		}).andRespond(withSuccess("{\"success\":true,\"result\":{\"message_id\":\"m1\",\"queued\":[\"test@example.com\"]}}", MediaType.APPLICATION_JSON));
		server.expect(request -> {}).andRespond(withSuccess("{\"success\":true,\"result\":{\"message_id\":\"m2\",\"suppressed_recipients\":[\"test@example.com\"]}}", MediaType.APPLICATION_JSON));
		handler.sendEmailHandlerManualAck(json.writeValueAsString(mail), delivery, channel);
		verify(channel).basicAck(12, false);
		props.setDeliveryTag(13);
		mail.setTemplateCode("email-validate-code");
		handler.sendEmailHandlerManualAck(json.writeValueAsString(mail), delivery, channel);
		verify(channel).basicNack(13, false, false);
		verifyNoMoreInteractions(channel);
		server.verify();
	}
}
