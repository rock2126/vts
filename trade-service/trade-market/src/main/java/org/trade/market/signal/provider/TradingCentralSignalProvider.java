package org.trade.market.signal.provider;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.signal.config.TradingSignalProperties;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.vo.TradingSignalVO;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Trading Central Technical Views API adapter.
 */
@Slf4j
@Component
public class TradingCentralSignalProvider implements TradingSignalProvider {

	public static final String CODE = "tradingcentral";

	private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private final TradingSignalProperties properties;
	private final HttpClient httpClient;

	public TradingCentralSignalProvider(TradingSignalProperties properties) {
		this.properties = properties;
		this.httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofMillis(Math.max(2000L, properties.getTradingcentral().getTimeoutMillis())))
			.build();
	}

	@Override
	public String getCode() {
		return CODE;
	}

	@Override
	public boolean isConfigured() {
		TradingSignalProperties.TradingCentralProperties cfg = properties.getTradingcentral();
		return cfg != null && StringUtils.hasText(cfg.getBaseUrl()) && StringUtils.hasText(cfg.getApiToken());
	}

	@Override
	public List<TradingSignalVO> fetchSignals(TradingSignalQuery query) {
		TradingSignalProperties.TradingCentralProperties cfg = properties.getTradingcentral();
		String base = trimTrailingSlash(cfg.getBaseUrl());
		String path = cfg.getSignalsPath().startsWith("/") ? cfg.getSignalsPath() : "/" + cfg.getSignalsPath();
		String url = base + path + "?category=" + urlEncode(query.getCategory()) + "&lang=" + urlEncode(query.getLang());

		Map<String, String> headers = new LinkedHashMap<>();
		headers.put("Accept", "application/json");
		if (StringUtils.hasText(cfg.getApiToken()) && StringUtils.hasText(cfg.getTokenHeader())) {
			String prefix = cfg.getTokenPrefix() != null ? cfg.getTokenPrefix() : "";
			headers.put(cfg.getTokenHeader(), prefix + cfg.getApiToken().trim());
		}

		HttpResponseData resp = sendRequest("GET", url, headers);
		if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
			throw new IllegalStateException("Trading Central API returned HTTP " + resp.statusCode());
		}
		return parseResponse(resp.body(), query.getCategory());
	}

	public List<TradingSignalVO> parseResponse(String json, String fallbackCategory) {
		if (!StringUtils.hasText(json)) {
			return Collections.emptyList();
		}
		Object parsed = JSON.parse(json);
		JSONArray array = null;
		if (parsed instanceof JSONArray arr) {
			array = arr;
		} else if (parsed instanceof JSONObject obj) {
			array = obj.getJSONArray("signals");
			if (array == null) array = obj.getJSONArray("items");
			if (array == null) array = obj.getJSONArray("data");
		}
		if (array == null || array.isEmpty()) {
			return Collections.emptyList();
		}
		List<TradingSignalVO> list = new ArrayList<>(array.size());
		for (int i = 0; i < array.size(); i++) {
			JSONObject item = array.getJSONObject(i);
			if (item == null) continue;
			String symbol = firstNonBlank(item.getString("symbol"), item.getString("instrumentName"), item.getString("name"));
			if (!StringUtils.hasText(symbol)) continue;

			String tradeSymbol = firstNonBlank(item.getString("tradeSymbol"), symbol.replace("/", "").replace(" ", ""));
			String dirRaw = firstNonBlank(item.getString("direction"), item.getString("bias"), "bullish").toLowerCase(Locale.ROOT);
			String direction = (dirRaw.contains("bear") || dirRaw.contains("down") || dirRaw.contains("sell")) ? "bearish" : "bullish";
			long ts = parseTimestamp(firstNonBlank(item.getString("publishedAtUtc"), item.getString("publishedAt"), item.getString("dateUtc")));

			list.add(TradingSignalVO.builder()
				.id(firstNonBlank(item.getString("id"), tradeSymbol + "-" + ts))
				.symbol(symbol)
				.tradeSymbol(tradeSymbol)
				.category(firstNonBlank(item.getString("category"), fallbackCategory, "forex").toLowerCase(Locale.ROOT))
				.timeframe(firstNonBlank(item.getString("timeframe"), item.getString("term"), "30 MIN").toUpperCase(Locale.ROOT))
				.publishedAtUtc(ISO_UTC.format(Instant.ofEpochMilli(ts)))
				.publishedTimestamp(ts)
				.publishedLabel(item.getString("publishedLabel"))
				.direction(direction)
				.expectedMove(firstNonBlank(item.getString("expectedMove"), item.getString("move"), "-"))
				.targetPrice(firstNonBlank(item.getString("targetPrice"), item.getString("target"), "-"))
				.pivotPrice(firstNonBlank(item.getString("pivotPrice"), item.getString("pivot"), "-"))
				.currentPrice(firstNonBlank(item.getString("currentPrice"), item.getString("referencePrice"), "-"))
				.resistances(extractStringList(item.getJSONArray("resistances")))
				.supports(extractStringList(item.getJSONArray("supports")))
				.decimals(item.getInteger("decimals") != null ? item.getInteger("decimals") : 4)
				.xLabels(extractStringList(item.getJSONArray("xLabels")))
				.chartImageUrl(firstNonBlank(item.getString("chartImageUrl"), item.getString("mediaUrl")))
				.preferredScenario(item.getString("preferredScenario"))
				.alternativeScenario(item.getString("alternativeScenario"))
				.attribution(firstNonBlank(item.getString("attribution"), "Research © 2026 Trading Central"))
				.build());
		}
		return list;
	}

	protected HttpResponseData sendRequest(String method, String url, Map<String, String> headers) {
		try {
			HttpRequest.Builder builder = HttpRequest.newBuilder()
				.uri(URI.create(url))
				.timeout(Duration.ofMillis(Math.max(2000L, properties.getTradingcentral().getTimeoutMillis())))
				.GET();
			if (headers != null) {
				headers.forEach(builder::header);
			}
			HttpResponse<String> resp = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			return new HttpResponseData(resp.statusCode(), resp.body());
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Trading Central HTTP call interrupted", ex);
		} catch (IOException ex) {
			throw new IllegalStateException("Trading Central HTTP call failed: " + ex.getMessage(), ex);
		}
	}

	public record HttpResponseData(int statusCode, String body) {}

	private static List<String> extractStringList(JSONArray arr) {
		if (arr == null || arr.isEmpty()) return Collections.emptyList();
		List<String> out = new ArrayList<>(arr.size());
		for (int i = 0; i < arr.size(); i++) {
			Object v = arr.get(i);
			if (v != null && StringUtils.hasText(String.valueOf(v))) {
				out.add(String.valueOf(v).trim());
			}
		}
		return out;
	}

	private static long parseTimestamp(String raw) {
		if (!StringUtils.hasText(raw)) return System.currentTimeMillis();
		try {
			return Instant.parse(raw.trim()).toEpochMilli();
		} catch (Exception ignored) {
		}
		try {
			return OffsetDateTime.parse(raw.trim()).toInstant().toEpochMilli();
		} catch (Exception ignored) {
		}
		return System.currentTimeMillis();
	}

	private static String trimTrailingSlash(String s) {
		return s != null && s.endsWith("/") ? s.substring(0, s.length() - 1) : (s != null ? s : "");
	}

	private static String urlEncode(String val) {
		return URLEncoder.encode(val == null ? "" : val, StandardCharsets.UTF_8);
	}

	private static String firstNonBlank(String... values) {
		for (String v : values) {
			if (StringUtils.hasText(v)) return v.trim();
		}
		return null;
	}
}
