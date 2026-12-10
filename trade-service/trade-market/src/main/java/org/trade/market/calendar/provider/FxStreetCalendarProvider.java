package org.trade.market.calendar.provider;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.calendar.config.EconomicCalendarProperties;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;
import org.trade.market.calendar.vo.EconomicCalendarHistoryPointVO;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * FXStreet Economic Calendar API v1 adapter.
 *
 * Supports OAuth2 Client Credentials ({@code https://authorization.fxstreet.com/v2/token}),
 * static Bearer token, or API Key header authentication.
 */
@Slf4j
@Component
public class FxStreetCalendarProvider implements EconomicCalendarProvider {

	public static final String CODE = "fxstreet";

	private static final DateTimeFormatter FXSTREET_ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private static final Map<String, String> LOCALE_TO_CULTURE = Map.ofEntries(
		Map.entry("zh-cn", "zh"),
		Map.entry("zh", "zh"),
		Map.entry("zh-tw", "zh-Hant"),
		Map.entry("zh-hk", "zh-Hant"),
		Map.entry("en-us", "en"),
		Map.entry("en", "en"),
		Map.entry("ja-jp", "ja"),
		Map.entry("ja", "ja"),
		Map.entry("id-id", "id"),
		Map.entry("id", "id"),
		Map.entry("vi-vn", "vi"),
		Map.entry("vi", "vi"),
		Map.entry("th-th", "th"),
		Map.entry("th", "th"),
		Map.entry("ms-my", "en")
	);

	private static final Map<String, String> COUNTRY_ALIAS_TO_ISO = Map.ofEntries(
		Map.entry("EMU", "EA"),
		Map.entry("EU", "EA"),
		Map.entry("EUR", "EA"),
		Map.entry("UK", "GB"),
		Map.entry("USA", "US"),
		Map.entry("JPN", "JP"),
		Map.entry("CHN", "CN"),
		Map.entry("CAN", "CA"),
		Map.entry("AUS", "AU"),
		Map.entry("NZL", "NZ"),
		Map.entry("CHE", "CH"),
		Map.entry("DEU", "DE"),
		Map.entry("FRA", "FR"),
		Map.entry("MEX", "MX"),
		Map.entry("ZAF", "ZA")
	);

	private static final Map<String, String> ISO_TO_FXSTREET_COUNTRY = Map.ofEntries(
		Map.entry("EA", "EMU"),
		Map.entry("GB", "UK")
	);

	private final EconomicCalendarProperties properties;
	private final HttpClient httpClient;
	private final ReentrantLock tokenLock = new ReentrantLock();

	private volatile String cachedAccessToken;
	private volatile long tokenExpiresAtEpochMillis;

	public FxStreetCalendarProvider(EconomicCalendarProperties properties) {
		this.properties = properties;
		this.httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofMillis(Math.max(2000L, properties.getFxstreet().getTimeoutMillis())))
			.build();
	}

	@Override
	public String getCode() {
		return CODE;
	}

	@Override
	public boolean isConfigured() {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		if (cfg == null || !StringUtils.hasText(cfg.getBaseUrl())) {
			return false;
		}
		boolean hasOAuth = StringUtils.hasText(cfg.getClientId()) && StringUtils.hasText(cfg.getClientSecret());
		boolean hasBearer = StringUtils.hasText(cfg.getAccessToken());
		boolean hasApiKey = StringUtils.hasText(cfg.getApiKey());
		return hasOAuth || hasBearer || hasApiKey;
	}

	@Override
	public List<EconomicCalendarEventVO> fetchEvents(EconomicCalendarQuery query) {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		String culture = resolveCulture(query.getLang());
		String fromUtc = normalizeUtcString(query.getFromUtc(), Instant.now().minus(Duration.ofHours(24)));
		String toUtc = normalizeUtcString(query.getToUtc(), Instant.now().plus(Duration.ofHours(24)));

		StringBuilder url = new StringBuilder();
		url.append(trimTrailingSlash(cfg.getBaseUrl()))
			.append('/').append(urlEncode(culture))
			.append("/api/v1/eventDates/")
			.append(urlEncode(fromUtc))
			.append('/')
			.append(urlEncode(toUtc));

		List<String> queryParts = new ArrayList<>();
		if (query.getCountries() != null && !query.getCountries().isEmpty()) {
			for (String code : query.getCountries()) {
				if (StringUtils.hasText(code)) {
					String upper = code.trim().toUpperCase(Locale.ROOT);
					String fxCode = ISO_TO_FXSTREET_COUNTRY.getOrDefault(upper, upper);
					queryParts.add("countries=" + urlEncode(fxCode));
				}
			}
		}
		if (query.getImpacts() != null && !query.getImpacts().isEmpty()) {
			for (Integer impact : query.getImpacts()) {
				String volatility = mapImpactToFxStreetVolatility(impact);
				if (volatility != null) {
					queryParts.add("volatilities=" + urlEncode(volatility));
				}
			}
		}
		if (!queryParts.isEmpty()) {
			url.append('?').append(String.join("&", queryParts));
		}

		String body = executeGet(url.toString());
		return parseEventDatesResponse(body);
	}

	@Override
	public EconomicCalendarDetailVO fetchEventDetail(String eventId, String eventDateId, String lang) {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		String culture = resolveCulture(lang);
		String base = trimTrailingSlash(cfg.getBaseUrl()) + "/" + urlEncode(culture) + "/api/v1";

		EconomicCalendarEventVO eventVO = null;
		String description = null;
		String source = null;
		String unit = null;

		if (StringUtils.hasText(eventDateId)) {
			try {
				String occurrenceBody = executeGet(base + "/eventDates/" + urlEncode(eventDateId));
				JSONObject occurrenceJson = JSON.parseObject(occurrenceBody);
				if (occurrenceJson != null) {
					eventVO = parseEventOccurrence(occurrenceJson);
					description = firstNonBlank(
						occurrenceJson.getString("description"),
						occurrenceJson.getString("eventDescription")
					);
					source = firstNonBlank(occurrenceJson.getString("source"), occurrenceJson.getString("sourceName"));
					unit = occurrenceJson.getString("unit");
				}
			} catch (Exception ex) {
				log.warn("FXStreet eventDate detail fetch failed for eventDateId={}: {}", eventDateId, ex.getMessage());
			}
		}

		if (StringUtils.hasText(eventId)) {
			try {
				String eventBody = executeGet(base + "/events/" + urlEncode(eventId));
				JSONObject eventJson = JSON.parseObject(eventBody);
				if (eventJson != null) {
					if (!StringUtils.hasText(description)) {
						description = firstNonBlank(
							eventJson.getString("description"),
							eventJson.getString("summary"),
							eventJson.getString("definition")
						);
					}
					if (!StringUtils.hasText(source)) {
						source = firstNonBlank(eventJson.getString("source"), eventJson.getString("sourceName"));
					}
					if (!StringUtils.hasText(unit)) {
						unit = eventJson.getString("unit");
					}
					if (eventVO == null) {
						eventVO = parseEventOccurrence(eventJson);
					} else if (!StringUtils.hasText(eventVO.getDescription()) && StringUtils.hasText(description)) {
						eventVO.setDescription(description);
					}
				}
			} catch (Exception ex) {
				log.warn("FXStreet event meta fetch failed for eventId={}: {}", eventId, ex.getMessage());
			}
		}

		List<EconomicCalendarHistoryPointVO> history = Collections.emptyList();
		if (StringUtils.hasText(eventId)) {
			String historyBody = executeGet(base + "/events/" + urlEncode(eventId) + "/historical");
			history = parseHistoricalResponse(historyBody, unit);
		}

		if (!StringUtils.hasText(unit)) {
			unit = history.stream()
				.map(EconomicCalendarHistoryPointVO::getUnit)
				.filter(StringUtils::hasText)
				.findFirst()
				.orElse(eventVO != null ? eventVO.getUnit() : "");
		}

		return EconomicCalendarDetailVO.builder()
			.provider(CODE)
			.fallback(false)
			.event(eventVO)
			.description(description)
			.source(source)
			.unit(unit)
			.history(history)
			.build();
	}

	/**
	 * Parse FXStreet eventDates JSON (supports both top-level array and wrapped object).
	 */
	public List<EconomicCalendarEventVO> parseEventDatesResponse(String json) {
		if (!StringUtils.hasText(json)) {
			return Collections.emptyList();
		}
		Object parsed = JSON.parse(json);
		JSONArray array = null;
		if (parsed instanceof JSONArray arr) {
			array = arr;
		} else if (parsed instanceof JSONObject obj) {
			array = obj.getJSONArray("eventDates");
			if (array == null) {
				array = obj.getJSONArray("items");
			}
			if (array == null) {
				array = obj.getJSONArray("data");
			}
		}
		if (array == null || array.isEmpty()) {
			return Collections.emptyList();
		}
		List<EconomicCalendarEventVO> result = new ArrayList<>(array.size());
		for (int i = 0; i < array.size(); i++) {
			JSONObject item = array.getJSONObject(i);
			if (item != null) {
				EconomicCalendarEventVO vo = parseEventOccurrence(item);
				if (vo != null) {
					result.add(vo);
				}
			}
		}
		return result;
	}

	/**
	 * Parse FXStreet historical endpoint JSON into ascending chronological points.
	 */
	public List<EconomicCalendarHistoryPointVO> parseHistoricalResponse(String json, String fallbackUnit) {
		if (!StringUtils.hasText(json)) {
			return Collections.emptyList();
		}
		Object parsed = JSON.parse(json);
		JSONArray array = null;
		if (parsed instanceof JSONArray arr) {
			array = arr;
		} else if (parsed instanceof JSONObject obj) {
			array = obj.getJSONArray("historical");
			if (array == null) {
				array = obj.getJSONArray("eventDates");
			}
			if (array == null) {
				array = obj.getJSONArray("data");
			}
		}
		if (array == null || array.isEmpty()) {
			return Collections.emptyList();
		}
		List<EconomicCalendarHistoryPointVO> points = new ArrayList<>(array.size());
		for (int i = 0; i < array.size(); i++) {
			JSONObject item = array.getJSONObject(i);
			if (item == null) {
				continue;
			}
			String dateUtc = firstNonBlank(item.getString("dateUtc"), item.getString("date"), item.getString("releaseDateUtc"));
			Long timestamp = parseTimestamp(dateUtc);
			if (timestamp == null) {
				continue;
			}
			String unit = firstNonBlank(item.getString("unit"), fallbackUnit);
			String potency = firstNonBlank(item.getString("potency"), item.getString("scale"));
			Double actualNum = parseNumeric(item.get("actual"));
			Double forecastNum = parseNumeric(item.containsKey("consensus") ? item.get("consensus") : item.get("forecast"));
			Double previousNum = parseNumeric(item.get("previous"));

			String displayActual = formatDisplayValue(
				item.getString("displayActual"), item.get("actual"), actualNum, unit, potency
			);
			String displayForecast = formatDisplayValue(
				firstNonBlank(item.getString("displayConsensus"), item.getString("displayForecast")),
				item.containsKey("consensus") ? item.get("consensus") : item.get("forecast"),
				forecastNum, unit, potency
			);
			String displayPrevious = formatDisplayValue(
				item.getString("displayPrevious"), item.get("previous"), previousNum, unit, potency
			);

			points.add(EconomicCalendarHistoryPointVO.builder()
				.id(firstNonBlank(item.getString("id"), item.getString("eventDateId"), String.valueOf(timestamp)))
				.dateUtc(FXSTREET_ISO_UTC.format(Instant.ofEpochMilli(timestamp)))
				.timestamp(timestamp)
				.actual(actualNum)
				.forecast(forecastNum)
				.previous(previousNum)
				.displayActual(displayActual)
				.displayForecast(displayForecast)
				.displayPrevious(displayPrevious)
				.unit(unit)
				.period(extractPeriod(item))
				.build());
		}
		points.sort(Comparator.comparingLong(EconomicCalendarHistoryPointVO::getTimestamp));
		return points;
	}

	private EconomicCalendarEventVO parseEventOccurrence(JSONObject item) {
		String id = firstNonBlank(item.getString("id"), item.getString("eventDateId"), item.getString("eventId"));
		String eventId = firstNonBlank(item.getString("eventId"), id);
		String name = firstNonBlank(item.getString("name"), item.getString("title"), item.getString("eventName"));
		if (!StringUtils.hasText(name)) {
			return null;
		}
		String dateUtcRaw = firstNonBlank(item.getString("dateUtc"), item.getString("date"));
		Long timestamp = parseTimestamp(dateUtcRaw);
		if (timestamp == null) {
			timestamp = System.currentTimeMillis();
		}
		String normalizedDateUtc = FXSTREET_ISO_UTC.format(Instant.ofEpochMilli(timestamp));
		String countryCode = normalizeCountryCode(firstNonBlank(item.getString("countryCode"), item.getString("country")));
		String countryName = firstNonBlank(item.getString("countryName"), countryCode);
		String currencyCode = firstNonBlank(item.getString("currencyCode"), item.getString("currency"));
		String unit = item.getString("unit");
		String potency = firstNonBlank(item.getString("potency"), item.getString("scale"));

		Double actualNum = parseNumeric(item.get("actual"));
		Object forecastRaw = item.containsKey("consensus") ? item.get("consensus") : item.get("forecast");
		Double forecastNum = parseNumeric(forecastRaw);
		Double previousNum = parseNumeric(item.get("previous"));

		String actual = formatDisplayValue(item.getString("displayActual"), item.get("actual"), actualNum, unit, potency);
		String forecast = formatDisplayValue(
			firstNonBlank(item.getString("displayConsensus"), item.getString("displayForecast")),
			forecastRaw, forecastNum, unit, potency
		);
		String previous = formatDisplayValue(item.getString("displayPrevious"), item.get("previous"), previousNum, unit, potency);

		Integer impact = parseImpact(item.get("volatility"), item.get("impact"));
		String eventType = detectEventType(item, name);

		return EconomicCalendarEventVO.builder()
			.id(id)
			.eventId(eventId)
			.name(name)
			.period(extractPeriod(item))
			.countryCode(countryCode)
			.countryName(countryName)
			.currencyCode(currencyCode)
			.dateUtc(normalizedDateUtc)
			.timestamp(timestamp)
			.impact(impact)
			.eventType(eventType)
			.actual(actual)
			.forecast(forecast)
			.previous(previous)
			.actualNum(actualNum)
			.forecastNum(forecastNum)
			.previousNum(previousNum)
			.unit(unit)
			.description(item.getString("description"))
			.source(firstNonBlank(item.getString("source"), item.getString("sourceName")))
			.hasHistory(!"holiday".equals(eventType))
			.build();
	}

	private String executeGet(String url) {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		Map<String, String> headers = new LinkedHashMap<>();
		headers.put("Accept", "application/json");
		if (StringUtils.hasText(cfg.getOrigin())) {
			headers.put("Origin", cfg.getOrigin());
		}
		if (StringUtils.hasText(cfg.getReferer())) {
			headers.put("Referer", cfg.getReferer());
		}
		String bearer = resolveBearerToken();
		if (StringUtils.hasText(bearer)) {
			headers.put("Authorization", "Bearer " + bearer);
		}
		if (StringUtils.hasText(cfg.getApiKey()) && StringUtils.hasText(cfg.getApiKeyHeader())) {
			headers.put(cfg.getApiKeyHeader(), cfg.getApiKey());
		}
		HttpResponseData response = sendRequest("GET", url, headers, null);
		if (response.statusCode() == 401 && hasOAuthCredentials()) {
			invalidateToken();
			String refreshed = resolveBearerToken();
			if (StringUtils.hasText(refreshed)) {
				headers.put("Authorization", "Bearer " + refreshed);
				response = sendRequest("GET", url, headers, null);
			}
		}
		if (response.statusCode() < 200 || response.statusCode() >= 300) {
			throw new IllegalStateException("FXStreet API returned HTTP " + response.statusCode() + " for " + url);
		}
		return response.body();
	}

	private String resolveBearerToken() {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		if (StringUtils.hasText(cfg.getAccessToken())) {
			return cfg.getAccessToken().trim();
		}
		if (!hasOAuthCredentials()) {
			return null;
		}
		long now = System.currentTimeMillis();
		if (StringUtils.hasText(cachedAccessToken) && now < tokenExpiresAtEpochMillis - 60_000L) {
			return cachedAccessToken;
		}
		tokenLock.lock();
		try {
			now = System.currentTimeMillis();
			if (StringUtils.hasText(cachedAccessToken) && now < tokenExpiresAtEpochMillis - 60_000L) {
				return cachedAccessToken;
			}
			String formBody = "grant_type=client_credentials"
				+ "&client_id=" + urlEncode(cfg.getClientId())
				+ "&client_secret=" + urlEncode(cfg.getClientSecret())
				+ "&scope=" + urlEncode(StringUtils.hasText(cfg.getScope()) ? cfg.getScope() : "calendar");

			Map<String, String> headers = new LinkedHashMap<>();
			headers.put("Content-Type", "application/x-www-form-urlencoded");
			headers.put("Accept", "application/json");
			HttpResponseData tokenResp = sendRequest("POST", cfg.getTokenUrl(), headers, formBody);
			if (tokenResp.statusCode() < 200 || tokenResp.statusCode() >= 300) {
				throw new IllegalStateException("FXStreet OAuth2 token request failed with HTTP " + tokenResp.statusCode());
			}
			JSONObject tokenJson = JSON.parseObject(tokenResp.body());
			String accessToken = tokenJson != null ? tokenJson.getString("access_token") : null;
			long expiresInSec = tokenJson != null && tokenJson.getLong("expires_in") != null
				? tokenJson.getLong("expires_in")
				: 3600L;
			if (!StringUtils.hasText(accessToken)) {
				throw new IllegalStateException("FXStreet OAuth2 response missing access_token");
			}
			cachedAccessToken = accessToken;
			tokenExpiresAtEpochMillis = System.currentTimeMillis() + Math.max(120L, expiresInSec) * 1000L;
			return cachedAccessToken;
		} finally {
			tokenLock.unlock();
		}
	}

	private boolean hasOAuthCredentials() {
		EconomicCalendarProperties.FxStreetProperties cfg = properties.getFxstreet();
		return cfg != null && StringUtils.hasText(cfg.getClientId()) && StringUtils.hasText(cfg.getClientSecret());
	}

	private void invalidateToken() {
		tokenLock.lock();
		try {
			cachedAccessToken = null;
			tokenExpiresAtEpochMillis = 0L;
		} finally {
			tokenLock.unlock();
		}
	}

	protected HttpResponseData sendRequest(String method, String url, Map<String, String> headers, String body) {
		try {
			HttpRequest.Builder builder = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.timeout(Duration.ofMillis(Math.max(2000L, properties.getFxstreet().getTimeoutMillis())));
			if (headers != null) {
				headers.forEach(builder::header);
			}
			if ("POST".equalsIgnoreCase(method)) {
				builder.POST(HttpRequest.BodyPublishers.ofString(body != null ? body : "", StandardCharsets.UTF_8));
			} else {
				builder.GET();
			}
			HttpResponse<String> resp = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			return new HttpResponseData(resp.statusCode(), resp.body());
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("FXStreet HTTP call interrupted", ex);
		} catch (IOException ex) {
			throw new IllegalStateException("FXStreet HTTP call failed: " + ex.getMessage(), ex);
		}
	}

	public record HttpResponseData(int statusCode, String body) {}

	private String resolveCulture(String lang) {
		if (StringUtils.hasText(lang)) {
			String mapped = LOCALE_TO_CULTURE.get(lang.trim().toLowerCase(Locale.ROOT));
			if (mapped != null) {
				return mapped;
			}
		}
		String defaultCulture = properties.getFxstreet().getDefaultCulture();
		return StringUtils.hasText(defaultCulture) ? defaultCulture : "zh";
	}

	private static String normalizeUtcString(String raw, Instant fallback) {
		Long ts = parseTimestamp(raw);
		Instant instant = ts != null ? Instant.ofEpochMilli(ts) : fallback;
		return FXSTREET_ISO_UTC.format(instant);
	}

	private static Long parseTimestamp(String raw) {
		if (!StringUtils.hasText(raw)) {
			return null;
		}
		String trimmed = raw.trim();
		try {
			return Instant.parse(trimmed).toEpochMilli();
		} catch (Exception ignored) {
		}
		try {
			return OffsetDateTime.parse(trimmed).toInstant().toEpochMilli();
		} catch (Exception ignored) {
		}
		try {
			return Long.parseLong(trimmed);
		} catch (Exception ignored) {
		}
		return null;
	}

	private static String normalizeCountryCode(String raw) {
		if (!StringUtils.hasText(raw)) {
			return "US";
		}
		String upper = raw.trim().toUpperCase(Locale.ROOT);
		return COUNTRY_ALIAS_TO_ISO.getOrDefault(upper, upper);
	}

	private static Integer parseImpact(Object volatilityObj, Object impactObj) {
		Object raw = volatilityObj != null ? volatilityObj : impactObj;
		if (raw == null) {
			return 1;
		}
		if (raw instanceof Number n) {
			int val = n.intValue();
			return Math.max(1, Math.min(3, val));
		}
		String str = String.valueOf(raw).trim().toUpperCase(Locale.ROOT);
		return switch (str) {
			case "HIGH", "3", "RED" -> 3;
			case "MEDIUM", "MODERATE", "2", "ORANGE", "YELLOW" -> 2;
			default -> 1;
		};
	}

	private static String mapImpactToFxStreetVolatility(Integer impact) {
		if (impact == null) {
			return null;
		}
		return switch (impact) {
			case 3 -> "HIGH";
			case 2 -> "MEDIUM";
			case 1 -> "LOW";
			default -> null;
		};
	}

	private static String detectEventType(JSONObject item, String name) {
		Boolean isHoliday = item.getBoolean("isHoliday");
		if (Boolean.TRUE.equals(isHoliday)) {
			return "holiday";
		}
		String category = firstNonBlank(item.getString("category"), item.getString("categoryName"), item.getString("eventType"));
		if (StringUtils.hasText(category) && category.toLowerCase(Locale.ROOT).contains("holiday")) {
			return "holiday";
		}
		if (Boolean.TRUE.equals(item.getBoolean("isAllDay"))
			&& (name.toLowerCase(Locale.ROOT).contains("holiday") || name.contains("休市") || name.contains("节"))) {
			return "holiday";
		}
		return "economic";
	}

	private static String extractPeriod(JSONObject item) {
		String period = firstNonBlank(item.getString("period"), item.getString("periodLabel"));
		if (StringUtils.hasText(period)) {
			return period.trim();
		}
		String periodType = item.getString("periodType");
		if (StringUtils.hasText(periodType) && !"NONE".equalsIgnoreCase(periodType)) {
			return periodType.trim();
		}
		return null;
	}

	private static Double parseNumeric(Object raw) {
		if (raw == null) {
			return null;
		}
		if (raw instanceof Number n) {
			return n.doubleValue();
		}
		String s = String.valueOf(raw).trim();
		if (!StringUtils.hasText(s) || "-".equals(s) || "null".equalsIgnoreCase(s)) {
			return null;
		}
		String cleaned = s.replaceAll("[^0-9.+\\-]", "");
		if (!StringUtils.hasText(cleaned)) {
			return null;
		}
		try {
			return Double.parseDouble(cleaned);
		} catch (NumberFormatException ex) {
			return null;
		}
	}

	private static String formatDisplayValue(String explicitDisplay, Object rawValue, Double numericValue, String unit, String potency) {
		if (StringUtils.hasText(explicitDisplay)) {
			return explicitDisplay.trim();
		}
		if (rawValue instanceof String str && StringUtils.hasText(str) && !"-".equals(str.trim())) {
			return str.trim();
		}
		if (numericValue == null) {
			return null;
		}
		DecimalFormat df = new DecimalFormat("0.###");
		String formatted = df.format(numericValue);
		String prefix = (numericValue > 0 && "%".equals(unit)) ? "+" : "";
		String suffix = (StringUtils.hasText(potency) ? potency.trim() : "")
			+ (StringUtils.hasText(unit) ? unit.trim() : "");
		return prefix + formatted + suffix;
	}

	private static String trimTrailingSlash(String s) {
		if (!StringUtils.hasText(s)) {
			return "";
		}
		return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
	}

	private static String urlEncode(String val) {
		return URLEncoder.encode(val == null ? "" : val, StandardCharsets.UTF_8);
	}

	private static String firstNonBlank(String... values) {
		for (String v : values) {
			if (StringUtils.hasText(v)) {
				return v.trim();
			}
		}
		return null;
	}
}
