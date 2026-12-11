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
	 * Active provider adapter code (default: worker).
	 */
	private String provider = "worker";

	/**
	 * News list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 60;

	/**
	 * News detail cache TTL in seconds.
	 */
	private long detailCacheTtlSeconds = 300;
}
