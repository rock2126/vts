package org.springblade.resource.sms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.props.SmsProperties;
import org.springframework.http.MediaType;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SmsProviderClientTest {
	private final ObjectMapper json = new ObjectMapper();
	private final RestClient.Builder builder = RestClient.builder();
	private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
	private final SmsProviderClient client = new SmsProviderClient(builder.build(), json);
	private final List<String> phones = List.of("5550100", "5550101");
	private final SmsData data = new SmsData(Map.of("code", "123456"));

	private SmsProperties config(String template) {
		SmsProperties config = new SmsProperties();
		config.setAccessKey("3000000000");
		config.setSecretKey("test-only");
		config.setTemplateId(template);
		config.setSignName("Test");
		return config;
	}

	@Test
	void tencentSignsAllRecipientsAndPropagatesIndividualRejection() {
		server.expect(request -> {
			var uri = UriComponentsBuilder.fromUri(request.getURI()).build();
			assertEquals("yun.tim.qq.com", uri.getHost());
			assertEquals("/v5/tlssmssvr/sendmultisms2", uri.getPath());
			assertEquals("3000000000", uri.getQueryParams().getFirst("sdkappid"));
			JsonNode body = json.readTree(((MockClientHttpRequest) request).getBodyAsBytes());
			assertEquals(42, body.get("tpl_id").intValue());
			assertEquals("852", body.at("/tel/0/nationcode").asText());
			assertEquals("5550101", body.at("/tel/1/mobile").asText());
			assertEquals("123456", body.at("/params/0").asText());
			String signed = "appkey=test-only&random=" + uri.getQueryParams().getFirst("random")
				+ "&time=" + body.get("time") + "&mobile=5550100,5550101";
			assertEquals(DigestUtils.sha256Hex(signed), body.get("sig").asText());
		}).andRespond(withSuccess("{\"result\":0,\"detail\":[{\"result\":0},{\"result\":1004}]}", MediaType.APPLICATION_JSON));
		var result = client.sendTencent(config("42"), "852", data, phones);
		assertFalse(result.isSuccess());
		assertEquals(1004, result.getCode());
		server.verify();
	}

	@Test
	void tencentRequiresExplicitAcknowledgement() {
		server.expect(request -> {}).andRespond(withSuccess("{}", MediaType.APPLICATION_JSON));
		server.expect(request -> {}).andRespond(withSuccess("{\"result\":0,\"detail\":[{\"result\":0}]}", MediaType.APPLICATION_JSON));
		assertFalse(client.sendTencent(config("42"), "86", data, List.of("5550100")).isSuccess());
		assertTrue(client.sendTencent(config("42"), "86", data, List.of("5550100")).isSuccess());
		server.verify();
	}

	@Test
	void submailUsesTemplateVariablesAndSignsOnlyProtocolFields() {
		server.expect(request -> assertEquals("https://api-v4.mysubmail.com/service/timestamp", request.getURI().toString()))
			.andRespond(withSuccess("{\"timestamp\":1700000000}", MediaType.APPLICATION_JSON));
		server.expect(request -> assertEquals("https://api-v4.mysubmail.com/sms/multixsend", request.getURI().toString())).andExpect(request -> {
			JsonNode body = json.readTree(((MockClientHttpRequest) request).getBodyAsBytes());
			assertEquals("Test", body.path("sms_signature").asText());
			String key = "3000000000test-only";
			String fields = "appid=3000000000&project=AbCd12&sign_type=md5&sign_version=2&timestamp=1700000000";
			assertEquals(DigestUtils.md5Hex(key + fields + key), body.path("signature").asText());
			JsonNode multi = json.readTree(body.get("multi").asText());
			assertEquals(2, multi.size());
			assertEquals("5550101", multi.at("/1/to").asText());
			assertEquals("123456", multi.at("/0/vars/code").asText());
		}).andRespond(withSuccess("[{\"status\":\"success\"},{\"status\":\"success\"}]", MediaType.APPLICATION_JSON));
		assertTrue(client.sendSubmail(config("AbCd12"), data, phones).isSuccess());
		server.verify();
	}

	@Test
	void submailReturnsPartialFailure() {
		server.expect(request -> {}).andRespond(withSuccess("{\"timestamp\":1700000000}", MediaType.APPLICATION_JSON));
		server.expect(request -> {}).andRespond(withSuccess("[{\"status\":\"success\"},{\"status\":\"error\",\"code\":105}]", MediaType.APPLICATION_JSON));
		var response = client.sendSubmail(config("AbCd12"), data, phones);
		assertFalse(response.isSuccess());
		assertEquals(105, response.getCode());
		server.verify();
	}
}
