package org.trade.market.news;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.market.insights.InsightsWorkerHttpClient;
import org.trade.market.insights.InsightsWorkerProperties;
import org.trade.market.news.config.MarketNewsProperties;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.provider.WorkerMarketNewsProvider;
import org.trade.market.news.service.MarketNewsService;
import org.trade.market.news.vo.MarketNewsItemVO;
import org.trade.market.news.vo.MarketNewsListResponseVO;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MarketNewsAdapterTest {

	private HttpServer server;

	@AfterEach
	void tearDown() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void queriesWorkerNewsAppliesTagFilterAndFetchesDetail() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/api/v1/news/articles", exchange -> {
			String path = exchange.getRequestURI().getPath();
			String payload;
			if (!path.equals("/api/v1/news/articles")) {
				payload = """
					{"code":0,"msg":"success","data":{
					  "id":"dHY6MQ","title":"美元指数延续强势","summary":"摘要","content":"第一段正文。\\n\\n第二段正文。",
					  "author":"Reuters","publishedAtUtc":"2026-12-11T02:30:00Z","publishedTimestamp":1796956200000,
					  "coverVariant":"forex","tags":["美元指数"],"tagCodes":["DXY"],"breaking":true
					},"meta":{"selectedAdapter":"tradingview-news","fallbackUsed":false,"fetchedAt":"2026-12-11T03:00:00Z","requestId":"req-1"}}
					""";
			} else {
				payload = """
					{"code":0,"msg":"success","data":[
					  {"id":"dHY6MQ","title":"美元指数延续强势","summary":"摘要","content":"正文","author":"Reuters","publishedAtUtc":"2026-12-11T02:30:00Z","publishedTimestamp":1796956200000,"coverVariant":"forex","tags":["美元指数"],"tagCodes":["DXY"],"breaking":true},
					  {"id":"dHY6Mg","title":"欧元/美元承压测试支撑","summary":"摘要2","content":"正文2","author":"FXStreet","publishedAtUtc":"2026-12-11T02:00:00Z","publishedTimestamp":1796954400000,"coverVariant":"forex","tags":["欧元/美元"],"tagCodes":["EURUSD"],"breaking":false}
					],"meta":{"selectedAdapter":"tradingview-news","fallbackUsed":false,"fetchedAt":"2026-12-11T03:00:00Z","requestId":"req-2"}}
					""";
			}
			byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().set("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, bytes.length);
			try (OutputStream os = exchange.getResponseBody()) {
				os.write(bytes);
			}
		});
		server.start();

		InsightsWorkerProperties workerProps = new InsightsWorkerProperties();
		workerProps.setBaseUrl("http://127.0.0.1:" + server.getAddress().getPort());
		WorkerMarketNewsProvider provider = new WorkerMarketNewsProvider(new InsightsWorkerHttpClient(workerProps));

		MarketNewsProperties props = new MarketNewsProperties();
		props.setProvider("worker");
		MarketNewsService service = new MarketNewsService(props, List.of(provider), null);

		MarketNewsQuery query = new MarketNewsQuery();
		query.setTag("EURUSD");
		query.setPage(1);
		query.setPageSize(6);
		query.setLang("zh-CN");

		MarketNewsListResponseVO res = service.queryNews(query);
		assertEquals("worker", res.getProvider());
		assertEquals(1, res.getTotal());
		assertEquals("dHY6Mg", res.getItems().get(0).getId());

		MarketNewsItemVO detail = service.queryNewsDetail("dHY6MQ", "zh-CN");
		assertNotNull(detail);
		assertTrue(detail.getContent().contains("第二段正文"));
	}
}
