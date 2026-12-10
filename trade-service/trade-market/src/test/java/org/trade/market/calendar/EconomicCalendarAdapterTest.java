package org.trade.market.calendar;

import org.junit.jupiter.api.Test;
import org.trade.market.calendar.config.EconomicCalendarProperties;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.provider.FxStreetCalendarProvider;
import org.trade.market.calendar.provider.MockEconomicCalendarProvider;
import org.trade.market.calendar.service.EconomicCalendarService;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;
import org.trade.market.calendar.vo.EconomicCalendarListResponseVO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EconomicCalendarAdapterTest {

	@Test
	void fxStreetAdapterParsesEventsAndHistoryAndUsesOAuth2Token() {
		EconomicCalendarProperties props = new EconomicCalendarProperties();
		props.getFxstreet().setClientId("demo-client-id");
		props.getFxstreet().setClientSecret("demo-client-secret");

		List<String> requestedUrls = new ArrayList<>();
		FxStreetCalendarProvider provider = new FxStreetCalendarProvider(props) {
			@Override
			protected HttpResponseData sendRequest(String method, String url, Map<String, String> headers, String body) {
				requestedUrls.add(method + " " + url);
				if (url.contains("/v2/token")) {
					return new HttpResponseData(200, "{\"access_token\":\"tok_test_123\",\"expires_in\":3600}");
				}
				assertEquals("Bearer tok_test_123", headers.get("Authorization"));
				if (url.contains("/eventDates/")) {
					String json = """
						[
						  {
						    "id": "occ-1",
						    "eventId": "us-gdpnow",
						    "name": "亚特兰大联储GDPNow",
						    "period": "四季度",
						    "countryCode": "US",
						    "countryName": "美国",
						    "currencyCode": "USD",
						    "dateUtc": "2026-12-09T16:00:00Z",
						    "volatility": "MEDIUM",
						    "actual": 1.5,
						    "consensus": null,
						    "previous": 1.6,
						    "unit": "%"
						  },
						  {
						    "id": "occ-2",
						    "eventId": "eu-holiday",
						    "name": "欧洲市场假期",
						    "countryCode": "EMU",
						    "currencyCode": "EUR",
						    "dateUtc": "2026-12-10T00:00:00Z",
						    "volatility": "LOW",
						    "category": "Bank Holiday",
						    "isHoliday": true
						  }
						]
						""";
					return new HttpResponseData(200, json);
				}
				if (url.endsWith("/events/us-gdpnow")) {
					return new HttpResponseData(200, """
						{
						  "eventId": "us-gdpnow",
						  "name": "亚特兰大联储GDPNow",
						  "description": "实时GDP增长预测模型",
						  "source": "Atlanta Fed",
						  "unit": "%"
						}
						""");
				}
				if (url.endsWith("/events/us-gdpnow/historical")) {
					return new HttpResponseData(200, """
						[
						  {"id":"h2","dateUtc":"2026-12-09T16:00:00Z","actual":1.5,"consensus":null,"previous":1.6,"unit":"%"},
						  {"id":"h1","dateUtc":"2026-12-02T16:00:00Z","actual":3.1,"consensus":2.9,"previous":2.8,"unit":"%"}
						]
						""");
				}
				return new HttpResponseData(404, "{}");
			}
		};

		assertTrue(provider.isConfigured());

		EconomicCalendarQuery query = new EconomicCalendarQuery();
		query.setFromUtc("2026-12-09T00:00:00Z");
		query.setToUtc("2026-12-10T23:59:59Z");
		query.setLang("zh-CN");

		List<EconomicCalendarEventVO> events = provider.fetchEvents(query);
		assertEquals(2, events.size());

		EconomicCalendarEventVO first = events.get(0);
		assertEquals("US", first.getCountryCode());
		assertEquals(2, first.getImpact());
		assertEquals("economic", first.getEventType());
		assertEquals("+1.5%", first.getActual());
		assertNull(first.getForecast());
		assertEquals("+1.6%", first.getPrevious());

		EconomicCalendarEventVO second = events.get(1);
		assertEquals("EA", second.getCountryCode());
		assertEquals("holiday", second.getEventType());
		assertEquals(1, second.getImpact());

		EconomicCalendarDetailVO detail = provider.fetchEventDetail("us-gdpnow", null, "zh-CN");
		assertEquals("实时GDP增长预测模型", detail.getDescription());
		assertEquals("Atlanta Fed", detail.getSource());
		assertEquals(2, detail.getHistory().size());
		// Sorted chronologically ascending
		assertEquals("h1", detail.getHistory().get(0).getId());
		assertEquals("h2", detail.getHistory().get(1).getId());
		assertTrue(requestedUrls.stream().anyMatch(u -> u.contains("/zh/api/v1/eventDates/")));
	}

	@Test
	void serviceFallsBackToMockAndAppliesConsistentFilters() {
		EconomicCalendarProperties props = new EconomicCalendarProperties();
		props.setProvider("fxstreet");
		props.setFallbackToMock(true);

		FxStreetCalendarProvider unconfiguredFxStreet = new FxStreetCalendarProvider(props);
		MockEconomicCalendarProvider mockProvider = new MockEconomicCalendarProvider();
		EconomicCalendarService service = new EconomicCalendarService(
			props,
			List.of(unconfiguredFxStreet, mockProvider),
			null
		);

		EconomicCalendarQuery query = new EconomicCalendarQuery();
		query.setFromUtc("2026-12-09T16:00:00Z");
		query.setToUtc("2026-12-10T15:59:59Z");
		query.setCountries(List.of("US"));
		query.setImpacts(List.of(3));
		query.setEventType("economic");
		query.setLang("zh-CN");

		EconomicCalendarListResponseVO resp = service.queryEvents(query);
		assertEquals(MockEconomicCalendarProvider.CODE, resp.getProvider());
		assertTrue(Boolean.TRUE.equals(resp.getFallback()));
		assertFalse(resp.getItems().isEmpty());
		assertTrue(resp.getItems().stream().allMatch(e -> "US".equals(e.getCountryCode()) && Integer.valueOf(3).equals(e.getImpact())));

		EconomicCalendarDetailVO detail = service.queryEventDetail("us-atlanta-fed-gdpnow", null, "zh-CN");
		assertNotNull(detail.getDescription());
		assertFalse(detail.getHistory().isEmpty());
	}
}
