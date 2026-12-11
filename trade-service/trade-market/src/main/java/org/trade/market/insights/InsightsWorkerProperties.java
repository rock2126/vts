package org.trade.market.insights;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Shared configuration for the self-hosted Cloudflare Worker insights aggregator.
 */
@Data
@Component
@ConfigurationProperties(prefix = "market.insights-worker")
public class InsightsWorkerProperties {

	/**
	 * Base URL of the deployed Cloudflare Worker aggregator
	 * (custom domain: https://insights.vtstrade.com).
	 */
	private String baseUrl = "https://insights.vtstrade.com";

	/**
	 * Optional shared token sent via X-Aggregator-Token when the Worker enforces auth.
	 */
	private String apiToken = "";

	/**
	 * Optional HTTP proxy URL (e.g. http://host.docker.internal:7890) for networks where workers.dev requires proxy.
	 */
	private String proxyUrl = "";

	/**
	 * HTTP connect and request timeout in milliseconds.
	 */
	private long timeoutMillis = 15000;
}
