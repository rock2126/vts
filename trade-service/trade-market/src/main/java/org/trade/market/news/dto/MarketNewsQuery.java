package org.trade.market.news.dto;

import lombok.Data;

/**
 * Unified market news query parameters across all news provider adapters.
 */
@Data
public class MarketNewsQuery {

	/**
	 * Optional tag filter (e.g. EURUSD, GBPUSD, USDJPY, AUDUSD, USDCAD, DXY, or tag display text).
	 */
	private String tag;

	/**
	 * Page number starting from 1.
	 */
	private Integer page = 1;

	/**
	 * Page size (default 6, max 50).
	 */
	private Integer pageSize = 6;

	/**
	 * Frontend locale (e.g. zh-CN, zh-TW, en-US).
	 */
	private String lang = "zh-CN";
}
