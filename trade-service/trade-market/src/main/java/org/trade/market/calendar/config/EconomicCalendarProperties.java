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
	 * Active provider adapter code (default: worker).
	 */
	private String provider = "worker";

	/**
	 * Event list cache TTL in seconds.
	 */
	private long cacheTtlSeconds = 60;

	/**
	 * Event detail & history cache TTL in seconds.
	 */
	private long historyCacheTtlSeconds = 300;
}
