package org.springblade.resource.sms;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.ProtocolType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.sms.AliSmsTemplate;
import org.springblade.core.sms.enums.SmsEnum;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.props.SmsProperties;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class VerificationTransportTest {
	private final SmsData otp = new SmsData(Map.of("code", "123456")).setKey("code");

	@Test
	void aliyunUsesNamedCodeAndDialingCodeAndChecksBusinessResult() throws Exception {
		var config = new SmsProperties();
		config.setSignName("VTS");
		config.setTemplateId("SMS_test");
		var sdk = mock(IAcsClient.class);
		var ok = new CommonResponse();
		ok.setHttpStatus(200);
		ok.setData("{\"Code\":\"OK\"}");
		var denied = new CommonResponse();
		denied.setHttpStatus(200);
		denied.setData("{\"Code\":\"isv.BUSINESS_LIMIT_CONTROL\"}");
		when(sdk.getCommonResponse(any())).thenReturn(ok, denied);
		var sender = new AliSmsTemplate(config, sdk, null);
		assertTrue(sender.sendMessage("852", otp, List.of("55550100")).isSuccess());
		var captured = ArgumentCaptor.forClass(CommonRequest.class);
		verify(sdk).getCommonResponse(captured.capture());
		var request = captured.getValue();
		assertEquals(ProtocolType.HTTPS, request.getSysProtocol());
		assertEquals("SendSms", request.getSysAction());
		assertEquals("85255550100", request.getSysQueryParameters().get("PhoneNumbers"));
		assertEquals("{\"code\":\"123456\"}", request.getSysQueryParameters().get("TemplateParam"));
		assertFalse(sender.sendMessage(otp, List.of("13900000000")).isSuccess());
		assertEquals(SmsEnum.ALI, SmsEnum.of("aliyun"));
	}

	@Test
	void twilioEncodesTemplateAndDistinguishesAcceptanceFromFailure() {
		var builder = RestClient.builder();
		var server = MockRestServiceServer.bindTo(builder).build();
		String suffix = "0".repeat(32);
		var sender = new TwilioSmsTemplate(builder.build(), new ObjectMapper(), null, "AC" + suffix, "test-token",
			"MG" + suffix, "HX" + suffix);
		server.expect(request -> {
			assertEquals("/2010-04-01/Accounts/AC" + suffix + "/Messages.json", request.getURI().getPath());
			assertTrue(request.getHeaders().getFirst("Authorization").startsWith("Basic "));
			String form = URLDecoder.decode(((MockClientHttpRequest) request).getBodyAsString(), StandardCharsets.UTF_8);
			assertTrue(form.contains("To=+85255550100"));
			assertTrue(form.contains("ContentVariables={\"1\":\"123456\"}"));
			assertTrue(form.contains("MessagingServiceSid=MG" + suffix));
			assertTrue(form.contains("ContentSid=HX" + suffix));
		}).andRespond(withSuccess("{\"sid\":\"SM" + suffix + "\",\"status\":\"queued\"}", MediaType.APPLICATION_JSON));
		server.expect(request -> {}).andRespond(withSuccess("{\"sid\":\"SM" + suffix + "\",\"status\":\"failed\"}", MediaType.APPLICATION_JSON));
		assertTrue(sender.sendMessage("+852", otp, List.of("55550100")).isSuccess());
		assertFalse(sender.sendMessage(otp, List.of("+85255550100")).isSuccess());
		assertFalse(sender.sendMessage(otp, List.of("bad")).isSuccess());
		server.verify();
	}
}
