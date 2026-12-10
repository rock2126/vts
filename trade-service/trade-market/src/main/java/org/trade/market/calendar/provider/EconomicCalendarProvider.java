package org.trade.market.calendar.provider;

import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;

import java.util.List;

/**
 * Adapter interface for external economic calendar data providers.
 * Implement this interface and register as a Spring Bean to plug in new data sources
 * (e.g. FXStreet, TradingEconomics, FMP, Jin10) without changing frontend or controller contracts.
 */
public interface EconomicCalendarProvider {

	/**
	 * Unique adapter code matching {@code market.economic-calendar.provider}.
	 */
	String getCode();

	/**
	 * Whether required credentials/configuration are present for live upstream calls.
	 */
	boolean isConfigured();

	/**
	 * Fetch economic calendar event occurrences within the query time range.
	 */
	List<EconomicCalendarEventVO> fetchEvents(EconomicCalendarQuery query);

	/**
	 * Fetch event description and historical actual vs forecast series.
	 */
	EconomicCalendarDetailVO fetchEventDetail(String eventId, String eventDateId, String lang);
}
