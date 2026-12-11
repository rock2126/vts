package org.trade.market.signal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Trading signals configuration properties.
 */
@Data
@Component
@ConfigurationProperties(prefix = "market.trading-signals")
public class TradingSignalProperties {

	/**
	 * Active provider adapter code (e.g. tradingcentral, mock).
	 */
	private String provider = "tradingcentral";

	/**
	 * Fall back to mock provider when active provider is unconfigured or fails.
	 */
	private boolean fallbackToMock = true;

	/**
	 * Signal list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 120;

	/**
	 * Trading Central Technical Views API configuration.
	 */
	private TradingCentralProperties tradingcentral = new TradingCentralProperties();

	@Data
	public static class TradingCentralProperties {

		/**
		 * Trading Central API base URL.
		 */
		private String baseUrl = "https://api.tradingcentral.com";

		/**
		 * Signal list endpoint path.
		 */
		private String signalsPath = "/v1/technical-views";

		/**
		 * Partner / API token.
		 */
		private String apiToken = "";

		/**
		 * Optional API key header name.
		 */
		private String tokenHeader = "Authorization";

		/**
		 * Optional token prefix (e.g. "Bearer ").
		 */
		private String tokenPrefix = "Bearer ";

		/**
		 * Request timeout in milliseconds.
		 */
		private long timeoutMillis = 10000;
	}
}
