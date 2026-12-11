package org.trade.market.news.provider;

import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.vo.MarketNewsItemVO;

import java.util.List;

/**
 * Adapter interface for external market news providers (e.g. FXStreet, TradingCentral, Jin10).
 */
public interface MarketNewsProvider {

	/**
	 * Unique adapter code matching {@code market.news.provider}.
	 */
	String getCode();

	/**
	 * Whether required credentials/configuration are present for live upstream calls.
	 */
	boolean isConfigured();

	/**
	 * Fetch news items matching the query.
	 */
	List<MarketNewsItemVO> fetchNews(MarketNewsQuery query);

	/**
	 * Fetch a single news item with full article body.
	 */
	MarketNewsItemVO fetchNewsDetail(String id, String lang);
}
