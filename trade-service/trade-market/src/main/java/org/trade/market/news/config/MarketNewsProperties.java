package org.trade.market.news.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Market news configuration properties.
 */
@Data
@Component
@ConfigurationProperties(prefix = "market.news")
public class MarketNewsProperties {

	/**
	 * Active provider adapter code (e.g. fxstreet, mock).
	 */
	private String provider = "fxstreet";

	/**
	 * Fall back to mock provider when active provider is unconfigured or fails.
	 */
	private boolean fallbackToMock = true;

	/**
	 * News list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 60;

	/**
	 * News detail cache TTL in seconds.
	 */
	private long detailCacheTtlSeconds = 300;

	/**
	 * FXStreet News v4 Post API configuration.
	 */
	private FxStreetNewsProperties fxstreet = new FxStreetNewsProperties();

	@Data
	public static class FxStreetNewsProperties {

		/**
		 * FXStreet News API base URL.
		 */
		private String baseUrl = "https://news-api.fxstreet.com";

		/**
		 * FXStreet OAuth2 token URL.
		 */
		private String tokenUrl = "https://authorization.fxstreet.com/v2/token";

		/**
		 * OAuth2 client id (falls back to FXSTREET_CLIENT_ID if unset).
		 */
		private String clientId = "";

		/**
		 * OAuth2 client secret (falls back to FXSTREET_CLIENT_SECRET if unset).
		 */
		private String clientSecret = "";

		/**
		 * OAuth2 scope.
		 */
		private String scope = "news";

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
		 * FXStreet v4 Post API filterType path segment (e.g. news, analysis).
		 */
		private String filterType = "news";

		/**
		 * FXStreet v4 Post API productFeature path segment.
		 */
		private String productFeature = "default";

		/**
		 * HTTP request timeout in milliseconds.
		 */
		private long timeoutMillis = 10000;

		/**
		 * Default culture code for FXStreet News API.
		 */
		private String defaultCulture = "zh-CN";
	}
}
