package org.trade.market.calendar;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.trade.market.calendar.config.EconomicCalendarProperties;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.provider.WorkerEconomicCalendarProvider;
import org.trade.market.calendar.service.EconomicCalendarService;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarListResponseVO;
import org.trade.market.insights.InsightsWorkerHttpClient;
import org.trade.market.insights.InsightsWorkerProperties;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class EconomicCalendarAdapterTest {

	private HttpServer server;

	@AfterEach
	void tearDown() {
		if (server != null) {
			server.stop(0);
		}
	}

	@Test
	void queriesWorkerEventsAppliesFiltersAndFetchesDetail() throws Exception {
		AtomicReference<String> receivedToken = new AtomicReference<>();
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/api/v1/calendar/events", exchange -> {
			receivedToken.set(exchange.getRequestHeaders().getFirst("X-Aggregator-Token"));
			String path = exchange.getRequestURI().getPath();
			String payload;
			if (path.endsWith("/detail")) {
				payload = """
					{"code":0,"msg":"success","data":{
					  "event":{"id":"ed-1","eventId":"ev-1","name":"美国CPI年率","countryCode":"US","currencyCode":"USD","impact":3,"eventType":"economic","actual":"2.7%","actualNum":2.7,"unit":"%"},
					  "description":"美国消费者物价指数年率",
					  "source":"BLS",
					  "unit":"%",
					  "history":[
					    {"id":"h-1","dateUtc":"2026-11-12T13:30:00Z","timestamp":1794490200000,"actual":2.6,"forecast":2.6,"previous":2.5,"displayActual":"2.6%","displayForecast":"2.6%","displayPrevious":"2.5%","unit":"%","period":"10月"},
					    {"id":"h-2","dateUtc":"2026-12-11T13:30:00Z","timestamp":1796995800000,"actual":2.7,"forecast":2.6,"previous":2.6,"displayActual":"2.7%","displayForecast":"2.6%","displayPrevious":"2.6%","unit":"%","period":"11月"}
					  ]
					},"meta":{"selectedAdapter":"fxsstatic","fallbackUsed":false,"fetchedAt":"2026-12-11T03:00:00Z","requestId":"req-1"}}
					""";
			} else {
				payload = """
					{"code":0,"msg":"success","data":[
					  {"id":"ed-1","eventId":"ev-1","name":"美国CPI年率","period":"11月","countryCode":"US","countryName":"美国","currencyCode":"USD","dateUtc":"2026-12-11T13:30:00Z","timestamp":1796995800000,"impact":3,"eventType":"economic","actual":"2.7%","forecast":"2.6%","previous":"2.5%","actualNum":2.7,"forecastNum":2.6,"previousNum":2.5,"unit":"%","hasHistory":true},
					  {"id":"ed-2","eventId":"ev-2","name":"日本工业产出","period":"11月","countryCode":"JP","countryName":"日本","currencyCode":"JPY","dateUtc":"2026-12-11T04:30:00Z","timestamp":1796963400000,"impact":1,"eventType":"economic","actual":"0.5%","forecast":"0.4%","previous":"0.2%","actualNum":0.5,"forecastNum":0.4,"previousNum":0.2,"unit":"%","hasHistory":true}
					],"meta":{"selectedAdapter":"fxsstatic","fallbackUsed":false,"fetchedAt":"2026-12-11T03:00:00Z","requestId":"req-2"}}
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
		workerProps.setApiToken("secret-token");
		InsightsWorkerHttpClient client = new InsightsWorkerHttpClient(workerProps);
		WorkerEconomicCalendarProvider provider = new WorkerEconomicCalendarProvider(client);

		EconomicCalendarProperties props = new EconomicCalendarProperties();
		props.setProvider("worker");
		EconomicCalendarService service = new EconomicCalendarService(props, List.of(provider), null);

		EconomicCalendarQuery query = new EconomicCalendarQuery();
		query.setFromUtc("2026-12-11T00:00:00Z");
		query.setToUtc("2026-12-11T23:59:59Z");
		query.setCountries(List.of("US"));
		query.setImpacts(List.of(3));
		query.setLang("zh-CN");

		EconomicCalendarListResponseVO res = service.queryEvents(query);
		assertEquals("worker", res.getProvider());
		assertEquals(Boolean.FALSE, res.getFallback());
		assertEquals(1, res.getItems().size());
		assertEquals("US", res.getItems().get(0).getCountryCode());
		assertEquals("secret-token", receivedToken.get());

		EconomicCalendarDetailVO detail = service.queryEventDetail("ev-1", "ed-1", "zh-CN");
		assertNotNull(detail);
		assertEquals("worker:fxsstatic", detail.getProvider());
		assertEquals(2, detail.getHistory().size());
		assertEquals(2.7, detail.getHistory().get(1).getActual());
	}
}
