package org.trade.market.news;

import org.junit.jupiter.api.Test;
import org.trade.market.news.config.MarketNewsProperties;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.provider.FxStreetNewsProvider;
import org.trade.market.news.provider.MockMarketNewsProvider;
import org.trade.market.news.service.MarketNewsService;
import org.trade.market.news.vo.MarketNewsItemVO;
import org.trade.market.news.vo.MarketNewsListResponseVO;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MarketNewsAdapterTest {

	@Test
	void fxStreetNewsAdapterParsesV4PostsAndOAuthToken() {
		MarketNewsProperties props = new MarketNewsProperties();
		props.getFxstreet().setClientId("demo-news-id");
		props.getFxstreet().setClientSecret("demo-news-secret");

		FxStreetNewsProvider provider = new FxStreetNewsProvider(props) {
			@Override
			protected HttpResponseData sendRequest(String method, String url, Map<String, String> headers, String body) {
				if (url.contains("/v2/token")) {
					return new HttpResponseData(200, "{\"access_token\":\"news_tok_99\",\"expires_in\":3600}");
				}
				assertEquals("Bearer news_tok_99", headers.get("Authorization"));
				return new HttpResponseData(200, """
					{
					  "posts": [
					    {
					      "id": "p-1",
					      "title": "瑞士国家银行将利率维持在0%不变",
					      "summary": "<p>瑞士央行（SNB）将关键政策利率维持在 0% 不变。</p>",
					      "content": "<p>第一段内容。</p><p>第二段内容。</p>",
					      "author": {"name": "Sagar Dua"},
					      "publishedDate": "2026-12-10T08:31:00Z",
					      "isBreaking": true,
					      "tags": [{"name": "瑞士央行"}, {"name": "EUR/USD"}]
					    }
					  ]
					}
					""");
			}
		};

		assertTrue(provider.isConfigured());
		MarketNewsQuery q = new MarketNewsQuery();
		q.setLang("zh-CN");
		List<MarketNewsItemVO> items = provider.fetchNews(q);
		assertEquals(1, items.size());
		assertEquals("Sagar Dua", items.get(0).getAuthor());
		assertTrue(Boolean.TRUE.equals(items.get(0).getBreaking()));
		assertTrue(items.get(0).getTagCodes().contains("EURUSD"));
		assertFalse(items.get(0).getSummary().contains("<p>"));
	}

	@Test
	void newsServiceFallsBackToMockAndPaginatesAndFiltersByTag() {
		MarketNewsProperties props = new MarketNewsProperties();
		props.setProvider("fxstreet");
		props.setFallbackToMock(true);

		MarketNewsService service = new MarketNewsService(
			props,
			List.of(new FxStreetNewsProvider(props), new MockMarketNewsProvider()),
			null
		);

		MarketNewsQuery page1 = new MarketNewsQuery();
		page1.setPage(1);
		page1.setPageSize(5);
		page1.setLang("zh-CN");
		MarketNewsListResponseVO resp1 = service.queryNews(page1);
		assertEquals("mock", resp1.getProvider());
		assertTrue(Boolean.TRUE.equals(resp1.getFallback()));
		assertEquals(5, resp1.getItems().size());
		assertTrue(Boolean.TRUE.equals(resp1.getHasMore()));

		MarketNewsQuery filtered = new MarketNewsQuery();
		filtered.setTag("EURUSD");
		filtered.setPage(1);
		filtered.setPageSize(10);
		filtered.setLang("zh-CN");
		MarketNewsListResponseVO resp2 = service.queryNews(filtered);
		assertFalse(resp2.getItems().isEmpty());
		assertTrue(resp2.getItems().stream().allMatch(i -> i.getTagCodes().contains("EURUSD")));
	}
}
