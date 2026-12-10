package org.trade.market.calendar.dto;

import lombok.Data;

import java.util.List;

/**
 * Unified economic calendar query parameters across all provider adapters.
 */
@Data
public class EconomicCalendarQuery {

	/**
	 * Range start in ISO-8601 UTC format (e.g. 2026-12-09T16:00:00Z).
	 */
	private String fromUtc;

	/**
	 * Range end in ISO-8601 UTC format (e.g. 2026-12-10T15:59:59Z).
	 */
	private String toUtc;

	/**
	 * ISO-2 country / region codes (e.g. US, CN, EA).
	 */
	private List<String> countries;

	/**
	 * Impact levels: 1 = Low, 2 = Medium, 3 = High.
	 */
	private List<Integer> impacts;

	/**
	 * Event type filter: all | economic | holiday.
	 */
	private String eventType = "all";

	/**
	 * Keyword filter on event name / country / period.
	 */
	private String keyword;

	/**
	 * Frontend locale (e.g. zh-CN, en-US, ja-JP).
	 */
	private String lang = "zh-CN";
}
