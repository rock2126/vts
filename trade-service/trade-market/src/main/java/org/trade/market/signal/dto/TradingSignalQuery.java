package org.trade.market.signal.dto;

import lombok.Data;

/**
 * Unified trading signals query parameters.
 */
@Data
public class TradingSignalQuery {

	/**
	 * Asset category: forex | crypto | stocks | indices | commodities | all.
	 */
	private String category = "forex";

	/**
	 * Search keyword matching symbol code or display name.
	 */
	private String keyword;

	/**
	 * Frontend locale (e.g. zh-CN, en-US).
	 */
	private String lang = "zh-CN";
}
