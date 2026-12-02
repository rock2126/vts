package org.springblade.resource.sms;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.codec.digest.DigestUtils;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Component
public class SmsProviderClient {

	private static final String TENCENT = "https://yun.tim.qq.com/v5/tlssmssvr/sendmultisms2";
	private static final String SUBMAIL = "https://api-v4.mysubmail.com";
	private final RestClient http;
	private final ObjectMapper json;

	@Autowired
	public SmsProviderClient(ObjectMapper json) {
		SimpleClientHttpRequestFactory transport = new SimpleClientHttpRequestFactory();
		transport.setConnectTimeout(5000);
		transport.setReadTimeout(15000);
		this.http = RestClient.builder().requestFactory(transport).build();
		this.json = json;
	}

	SmsProviderClient(RestClient http, ObjectMapper json) {
		this.http = http;
		this.json = json;
	}

	SmsResponse sendTencent(SmsProperties config, String nationCode, SmsData data, Collection<String> phones) {
		try {
			if (phones == null || phones.isEmpty() || phones.size() > 200) {
				return new SmsResponse(false, 400, "Invalid Tencent SMS recipient count");
			}
			List<String> numbers = List.copyOf(phones);
			long nonce = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
			long time = Instant.now().getEpochSecond();
			String signature = DigestUtils.sha256Hex("appkey=" + config.getSecretKey() + "&random=" + nonce
				+ "&time=" + time + "&mobile=" + String.join(",", numbers));
			var recipients = numbers.stream().map(phone -> Map.of("nationcode", nationCode, "mobile", phone)).toList();
			var request = Map.of("tel", recipients, "tpl_id", Long.parseLong(config.getTemplateId()),
				"params", data.getParams().values(), "sign", config.getSignName() == null ? "" : config.getSignName(),
				"sig", signature, "time", time, "extend", "", "ext", "");
			JsonNode reply = http.post().uri(TENCENT + "?sdkappid={id}&random={nonce}", config.getAccessKey(), nonce)
				.contentType(MediaType.APPLICATION_JSON).body(request).retrieve().body(JsonNode.class);
			if (reply == null || !reply.path("result").isIntegralNumber()) {
				return invalidReply();
			}
			int code = reply.get("result").intValue();
			if (code != 0) {
				return new SmsResponse(false, code, "Tencent rejected SMS");
			}
			JsonNode details = reply.path("detail");
			if (!details.isArray() || details.size() != numbers.size()) {
				return invalidReply();
			}
			for (JsonNode item : details) {
				if (!item.path("result").isIntegralNumber()) {
					return invalidReply();
				}
				int recipientCode = item.get("result").intValue();
				if (recipientCode != 0) {
					return new SmsResponse(false, recipientCode, "Tencent rejected a recipient");
				}
			}
			return new SmsResponse(true, 0, "OK");
		} catch (RuntimeException e) {
			return new SmsResponse(false, 502, "Tencent SMS request failed");
		}
	}

	SmsResponse sendSubmail(SmsProperties config, SmsData data, Collection<String> phones) {
		try {
			if (phones == null || phones.isEmpty()) {
				return new SmsResponse(false, 400, "Missing SUBMAIL recipients");
			}
			var recipients = phones.stream().map(phone -> Map.of("to", phone, "vars", data.getParams())).toList();
			JsonNode clock = http.get().uri(SUBMAIL + "/service/timestamp").retrieve().body(JsonNode.class);
			if (clock == null || !clock.path("timestamp").asText("").matches("[0-9]+")) {
				return invalidReply();
			}
			var request = new TreeMap<String, String>();
			request.put("appid", config.getAccessKey());
			request.put("project", config.getTemplateId());
			request.put("timestamp", clock.get("timestamp").asText());
			request.put("sign_type", "md5");
			request.put("sign_version", "2");
			String fields = request.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue())
				.collect(Collectors.joining("&"));
			String key = config.getAccessKey() + config.getSecretKey();
			request.put("signature", DigestUtils.md5Hex(key + fields + key));
			request.put("multi", json.writeValueAsString(recipients));
			if (StringUtils.hasText(config.getSignName())) {
				request.put("sms_signature", config.getSignName());
			}
			JsonNode reply = http.post().uri(SUBMAIL + "/sms/multixsend").contentType(MediaType.APPLICATION_JSON)
				.body(request).retrieve().body(JsonNode.class);
			if (reply == null || !reply.isArray() || reply.size() != recipients.size()) {
				return invalidReply();
			}
			for (JsonNode item : reply) {
				if (!"success".equals(item.path("status").asText())) {
					return new SmsResponse(false, item.path("code").asInt(502), "SUBMAIL rejected a recipient");
				}
			}
			return new SmsResponse(true, 0, "OK");
		} catch (JsonProcessingException | RuntimeException e) {
			return new SmsResponse(false, 502, "SUBMAIL SMS request failed");
		}
	}

	private static SmsResponse invalidReply() {
		return new SmsResponse(false, 502, "Incomplete SMS provider response");
	}
}
