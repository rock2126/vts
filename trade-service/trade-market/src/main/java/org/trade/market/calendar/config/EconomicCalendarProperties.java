package org.trade.market.calendar.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Economic calendar configuration properties.
 */
@Data
@Component
@ConfigurationProperties(prefix = "market.economic-calendar")
public class EconomicCalendarProperties {

	/**
	 * Active provider adapter code (e.g. fxstreet, mock).
	 */
	private String provider = "fxstreet";

	/**
	 * Fall back to mock provider when active provider is unconfigured or fails.
	 */
	private boolean fallbackToMock = true;

	/**
	 * Event list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 60;

	/**
	 * Event detail & history cache TTL in seconds.
	 */
	private long historyCacheTtlSeconds = 300;

	/**
	 * FXStreet provider configuration.
	 */
	private FxStreetProperties fxstreet = new FxStreetProperties();

	@Data
	public static class FxStreetProperties {

		/**
		 * FXStreet calendar API base URL.
		 */
		private String baseUrl = "https://calendar-api.fxstreet.com";

		/**
		 * FXStreet OAuth2 token URL.
		 */
		private String tokenUrl = "https://authorization.fxstreet.com/v2/token";

		/**
		 * OAuth2 client id (public key).
		 */
		private String clientId = "";

		/**
		 * OAuth2 client secret (private key).
		 */
		private String clientSecret = "";

		/**
		 * OAuth2 scope.
		 */
		private String scope = "calendar";

		/**
		 * Optional static Bearer access token.
		 */
		private String accessToken = "";

		/**
		 * Optional API key header value.
		 */
		private String apiKey = "";

		/**
		 * Optional API key header name.
		 */
		private String apiKeyHeader = "X-API-Key";

		/**
		 * Request Origin header.
		 */
		private String origin = "https://calendar.fxstreet.com";

		/**
		 * Request Referer header.
		 */
		private String referer = "https://calendar.fxstreet.com/";

		/**
		 * HTTP request timeout in milliseconds.
		 */
		private long timeoutMillis = 10000;

		/**
		 * Default culture code for FXStreet API.
		 */
		private String defaultCulture = "zh";
	}
}
