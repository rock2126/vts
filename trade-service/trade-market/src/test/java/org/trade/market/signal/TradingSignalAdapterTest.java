package org.trade.market.signal;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.market.insights.InsightsWorkerHttpClient;
import org.trade.market.insights.InsightsWorkerProperties;
import org.trade.market.signal.config.TradingSignalProperties;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.provider.WorkerTradingSignalProvider;
import org.trade.market.signal.service.TradingSignalService;
import org.trade.market.signal.vo.TradingSignalListResponseVO;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TradingSignalAdapterTest {

	private HttpServer server;

	@AfterEach
	void tearDown() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void queriesWorkerSignalsAndFiltersByKeyword() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/api/v1/signals", exchange -> {
			String payload = """
				{"code":0,"msg":"success","data":[
				  {"id":"tv-sig-eurusd","symbol":"EUR/USD","tradeSymbol":"EURUSD","category":"forex","timeframe":"30 MIN","publishedAtUtc":"2026-12-11T03:00:00Z","publishedTimestamp":1796958000000,"publishedLabel":"Friday, December 11, 2026 03:00:00 AM UTC","direction":"bullish","expectedMove":"25 - 60 PIPS","targetPrice":"1.0860","pivotPrice":"1.0800","currentPrice":"1.0825","resistances":["1.0860","1.0910"],"supports":["1.0760","1.0720"],"decimals":4,"xLabels":["Dec 11"],"preferredScenario":"在 1.0800 之上看涨","alternativeScenario":"若有效跌破 1.0800 则看跌","attribution":"技术分析聚合 · VTS Insights Worker"},
				  {"id":"tv-sig-xauusd","symbol":"XAU/USD","tradeSymbol":"XAUUSD","category":"commodities","timeframe":"30 MIN","publishedAtUtc":"2026-12-11T03:00:00Z","publishedTimestamp":1796958000000,"publishedLabel":"Friday, December 11, 2026 03:00:00 AM UTC","direction":"bearish","expectedMove":"1.20%","targetPrice":"2,620.00","pivotPrice":"2,650.00","currentPrice":"2,642.00","resistances":["2,665.00","2,680.00"],"supports":["2,620.00","2,605.00"],"decimals":2,"xLabels":["Dec 11"],"preferredScenario":"在 2,650.00 之下看跌","alternativeScenario":"突破 2,650.00 则看涨","attribution":"技术分析聚合 · VTS Insights Worker"}
				],"meta":{"selectedAdapter":"tradingview-scanner","fallbackUsed":false,"fetchedAt":"2026-12-11T03:00:00Z","requestId":"req-3"}}
				""";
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
		WorkerTradingSignalProvider provider = new WorkerTradingSignalProvider(new InsightsWorkerHttpClient(workerProps));

		TradingSignalProperties props = new TradingSignalProperties();
		props.setProvider("worker");
		TradingSignalService service = new TradingSignalService(props, List.of(provider), null);

		TradingSignalQuery query = new TradingSignalQuery();
		query.setCategory("forex");
		query.setLang("zh-CN");

		TradingSignalListResponseVO res = service.querySignals(query);
		assertEquals("worker", res.getProvider());
		assertEquals(Boolean.FALSE, res.getFallback());
		assertEquals(1, res.getItems().size());
		assertEquals("EURUSD", res.getItems().get(0).getTradeSymbol());

		TradingSignalQuery kwQuery = new TradingSignalQuery();
		kwQuery.setCategory("forex");
		kwQuery.setKeyword("XAU");
		kwQuery.setLang("zh-CN");
		TradingSignalListResponseVO kwRes = service.querySignals(kwQuery);
		assertEquals(1, kwRes.getItems().size());
		assertEquals("XAUUSD", kwRes.getItems().get(0).getTradeSymbol());
	}
}
