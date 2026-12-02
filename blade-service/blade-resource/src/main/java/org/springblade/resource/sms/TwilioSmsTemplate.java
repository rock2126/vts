package org.springblade.resource.sms;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.CachedSmsTemplate;
import org.springblade.core.sms.SmsPhoneNumber;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TwilioSmsTemplate extends CachedSmsTemplate {
	private static final Set<String> ACCEPTED = Set.of("accepted", "queued", "sending", "sent", "delivered");
	private final RestClient http;
	private final ObjectMapper json;
	private final String accountSid;
	private final String authToken;
	private final String sender;
	private final String contentSid;

	public TwilioSmsTemplate(RestClient http, ObjectMapper json, BladeRedis redis, String accountSid,
							 String authToken, String sender, String contentSid) {
		super(redis);
		if (accountSid == null || !accountSid.matches("AC[0-9a-fA-F]{32}") || authToken == null || authToken.isBlank()
			|| sender == null || sender.isBlank() || contentSid == null || !contentSid.matches("HX[0-9a-fA-F]{32}")) {
			throw new IllegalArgumentException("Incomplete Twilio SMS configuration");
		}
		this.http = http;
		this.json = json;
		this.accountSid = accountSid;
		this.authToken = authToken;
		this.sender = sender;
		this.contentSid = contentSid;
	}

	@Override
	public SmsResponse sendMessage(SmsData data, Collection<String> phones) {
		return sendMessage(null, data, phones);
	}

	@Override
	public SmsResponse sendMessage(String nationCode, SmsData data, Collection<String> phones) {
		if (phones == null || phones.isEmpty()) {
			return new SmsResponse(false, 400, "Missing recipient");
		}
		int accepted = 0;
		try {
			List<String> recipients = phones.stream().map(p -> SmsPhoneNumber.international(nationCode, p)).toList();
			Map<String, String> variables = data.getParams();
			if ("code".equals(data.getKey()) && variables.size() == 1 && variables.containsKey("code")) {
				variables = Map.of("1", variables.get("code"));
			}
			var form = new LinkedMultiValueMap<String, String>();
			form.set(sender.matches("MG[0-9a-fA-F]{32}") ? "MessagingServiceSid" : "From", sender);
			form.set("ContentSid", contentSid);
			form.set("ContentVariables", json.writeValueAsString(variables));
			for (String recipient : recipients) {
				form.set("To", recipient);
				JsonNode reply = http.post()
					.uri("https://api.twilio.com/2010-04-01/Accounts/{account}/Messages.json", accountSid)
					.headers(headers -> headers.setBasicAuth(accountSid, authToken))
					.contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(JsonNode.class);
				if (reply == null || !reply.path("sid").asText("").matches("(SM|MM)[0-9a-fA-F]{32}")
					|| !ACCEPTED.contains(reply.path("status").asText(""))) {
					return new SmsResponse(false, 502, "Twilio did not confirm acceptance. Confirmed recipients: " + accepted);
				}
				accepted++;
			}
			return new SmsResponse(true, 201, "Accepted");
		} catch (IllegalArgumentException | JsonProcessingException invalid) {
			return new SmsResponse(false, 400, "Invalid SMS request");
		} catch (RestClientException failure) {
			return new SmsResponse(false, 502, "Twilio request failed. Confirmed recipients: " + accepted);
		}
	}
}
