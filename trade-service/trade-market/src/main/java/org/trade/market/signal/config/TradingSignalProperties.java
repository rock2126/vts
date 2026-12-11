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
	 * Active provider adapter code (default: worker).
	 */
	private String provider = "worker";

	/**
	 * Signal list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 120;
}
