package org.springblade.plugin.email.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "vts.email.verification.provider", havingValue = "cloudflare")
public class CloudflareVerificationEmail {
	private final RestClient http;
	private final ObjectMapper json;
	private final String account;
	private final String token;
	private final String from;

	@Autowired
	public CloudflareVerificationEmail(ObjectMapper json, @Value("${vts.email.cloudflare.account:}") String account,
			@Value("${vts.email.cloudflare.token:}") String token, @Value("${vts.email.cloudflare.from:}") String from) {
		this(client(), json, account, token, from);
	}

	CloudflareVerificationEmail(RestClient http, ObjectMapper json, String account, String token, String from) {
		if (!account.matches("[a-fA-F0-9]{32}") || token.isBlank() || from.isBlank()) {
			throw new IllegalArgumentException("Cloudflare Email Sending requires an account ID, token and sender address");
		}
		this.http = http;
		this.json = json;
		this.account = account;
		this.token = token;
		this.from = from;
	}

	private static RestClient client() {
		var transport = new SimpleClientHttpRequestFactory();
		transport.setConnectTimeout(5000);
		transport.setReadTimeout(15000);
		return RestClient.builder().requestFactory(transport).build();
	}

	public void send(TemplateEmailVO message) throws IOException {
		String to = message.getToEmail();
		JsonNode params = json.readTree(message.getTemplateParam());
		String code = params == null ? "" : params.path("code").asText("");
		if (to == null || to.isBlank() || !code.matches("[0-9]{6}")) {
			throw new IllegalArgumentException("Invalid verification email");
		}
		String language = String.valueOf(message.getLanguage()).toLowerCase(Locale.ROOT);
		String subject = "Your verification code";
		String text = "Your verification code is " + code + ".";
		if (language.startsWith("zh")) {
			boolean traditional = language.contains("tw") || language.contains("hk") || language.contains("hant");
			subject = traditional ? "您的驗證碼" : "您的验证码";
			text = subject + "：" + code;
		}
		byte[] body = json.writeValueAsBytes(Map.of("from", from, "to", to, "subject", subject, "text", text));
		JsonNode reply = http.post()
			.uri("https://api.cloudflare.com/client/v4/accounts/{account}/email/sending/send", account)
			.headers(headers -> headers.setBearerAuth(token)).contentType(MediaType.APPLICATION_JSON)
			.contentLength(body.length).body(body)
			.retrieve().body(JsonNode.class);
		if (reply == null || !reply.path("success").asBoolean(false)) {
			throw new IOException("Cloudflare Email Sending rejected the request");
		}
		JsonNode result = reply.path("result");
		if (result.path("message_id").asText("").isBlank()
			|| !(contains(result.path("queued"), to) || contains(result.path("delivered"), to))
			|| contains(result.path("permanent_bounces"), to) || contains(result.path("suppressed_recipients"), to)) {
			throw new IOException("Cloudflare did not accept the verification recipient");
		}
	}

	private static boolean contains(JsonNode addresses, String recipient) {
		for (JsonNode address : addresses) {
			if (recipient.equalsIgnoreCase(address.asText())) {
				return true;
			}
		}
		return false;
	}
}
