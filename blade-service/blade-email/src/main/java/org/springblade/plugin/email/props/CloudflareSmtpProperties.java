package org.springblade.plugin.email.props;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cloudflare Email Sending SMTP configuration.
 */
@Data
@ConfigurationProperties(prefix = "vts.email.cloudflare")
public class CloudflareSmtpProperties {

	private String token;

	@Value("${CLOUDFLARE_API_TOKEN:}")
	private String apiToken;

	private String from;

	private String username = "api_token";

	private String smtpHost = "smtp.mx.cloudflare.net";

	private Integer smtpPort = 465;

	public String getEffectiveToken() {
		return token != null && !token.isBlank() ? token : apiToken;
	}

	public boolean isConfigured() {
		String effectiveToken = getEffectiveToken();
		return effectiveToken != null && !effectiveToken.isBlank() && from != null && !from.isBlank();
	}
}
