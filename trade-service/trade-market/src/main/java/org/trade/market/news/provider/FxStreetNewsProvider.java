package org.trade.market.news.provider;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.news.config.MarketNewsProperties;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.vo.MarketNewsItemVO;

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
import java.util.concurrent.locks.ReentrantLock;

/**
 * FXStreet News v4 Post API adapter.
 */
@Slf4j
@Component
public class FxStreetNewsProvider implements MarketNewsProvider {

	public static final String CODE = "fxstreet";

	private static final DateTimeFormatter ISO_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
		.withZone(ZoneOffset.UTC);

	private static final Map<String, String> LOCALE_TO_CULTURE = Map.ofEntries(
		Map.entry("zh-cn", "zh-CN"),
		Map.entry("zh", "zh-CN"),
		Map.entry("zh-tw", "zh-TW"),
		Map.entry("zh-hk", "zh-TW"),
		Map.entry("en-us", "en-US"),
		Map.entry("en", "en-US"),
		Map.entry("ja-jp", "ja-JP"),
		Map.entry("ja", "ja-JP"),
		Map.entry("id-id", "id-ID"),
		Map.entry("vi-vn", "vi-VN"),
		Map.entry("th-th", "th-TH"),
		Map.entry("ms-my", "en-US")
	);

	private final MarketNewsProperties properties;
	private final HttpClient httpClient;
	private final ReentrantLock tokenLock = new ReentrantLock();

	private volatile String cachedAccessToken;
	private volatile long tokenExpiresAtEpochMillis;

	public FxStreetNewsProvider(MarketNewsProperties properties) {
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
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
		if (cfg == null || !StringUtils.hasText(cfg.getBaseUrl())) {
			return false;
		}
		boolean hasOAuth = StringUtils.hasText(cfg.getClientId()) && StringUtils.hasText(cfg.getClientSecret());
		boolean hasBearer = StringUtils.hasText(cfg.getAccessToken());
		boolean hasApiKey = StringUtils.hasText(cfg.getApiKey());
		return hasOAuth || hasBearer || hasApiKey;
	}

	@Override
	public List<MarketNewsItemVO> fetchNews(MarketNewsQuery query) {
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
		String culture = resolveCulture(query.getLang());
		int page = query.getPage() != null && query.getPage() > 0 ? query.getPage() : 1;
		int take = query.getPageSize() != null && query.getPageSize() > 0 ? Math.min(50, query.getPageSize()) : 20;

		String base = trimTrailingSlash(cfg.getBaseUrl()) + "/v4/" + urlEncode(culture) + "/post/"
			+ urlEncode(cfg.getFilterType()) + "/" + urlEncode(cfg.getProductFeature());

		String url;
		if (StringUtils.hasText(query.getTag())) {
			url = base + "/" + urlEncode(query.getTag().trim()) + "/" + page + "/" + take;
		} else {
			url = base + "/" + page + "/" + take;
		}

		String body = executeGet(url);
		return parseNewsListResponse(body);
	}

	@Override
	public MarketNewsItemVO fetchNewsDetail(String id, String lang) {
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
		String culture = resolveCulture(lang);
		String url = trimTrailingSlash(cfg.getBaseUrl()) + "/v4/" + urlEncode(culture) + "/post/" + urlEncode(id);
		String body = executeGet(url);
		JSONObject json = JSON.parseObject(body);
		if (json == null) {
			return null;
		}
		JSONObject item = json.containsKey("post") && json.getJSONObject("post") != null
			? json.getJSONObject("post")
			: json;
		return parseSinglePost(item);
	}

	public List<MarketNewsItemVO> parseNewsListResponse(String json) {
		if (!StringUtils.hasText(json)) {
			return Collections.emptyList();
		}
		Object parsed = JSON.parse(json);
		JSONArray array = null;
		if (parsed instanceof JSONArray arr) {
			array = arr;
		} else if (parsed instanceof JSONObject obj) {
			array = obj.getJSONArray("posts");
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
		List<MarketNewsItemVO> result = new ArrayList<>(array.size());
		for (int i = 0; i < array.size(); i++) {
			JSONObject obj = array.getJSONObject(i);
			if (obj != null) {
				MarketNewsItemVO vo = parseSinglePost(obj);
				if (vo != null) {
					result.add(vo);
				}
			}
		}
		return result;
	}

	private MarketNewsItemVO parseSinglePost(JSONObject item) {
		String id = firstNonBlank(item.getString("id"), item.getString("postId"));
		String title = firstNonBlank(item.getString("title"), item.getString("headline"));
		if (!StringUtils.hasText(title)) {
			return null;
		}

		String rawContent = firstNonBlank(item.getString("content"), item.getString("body"), item.getString("text"));
		String rawSummary = firstNonBlank(item.getString("summary"), item.getString("description"), item.getString("lead"));
		String cleanContent = stripHtml(rawContent);
		String cleanSummary = StringUtils.hasText(rawSummary) ? stripHtml(rawSummary) : truncateSummary(cleanContent, 190);
		if (!StringUtils.hasText(cleanContent)) {
			cleanContent = cleanSummary;
		}

		String author = extractAuthor(item);
		String publishedRaw = firstNonBlank(item.getString("publishedDate"), item.getString("publishedAt"), item.getString("dateUtc"));
		long ts = parseTimestamp(publishedRaw);
		String imageUrl = extractImageUrl(item);
		List<String> tags = extractTags(item);
		List<String> tagCodes = inferTagCodes(tags, title + " " + cleanSummary);
		boolean breaking = Boolean.TRUE.equals(item.getBoolean("isBreaking"))
			|| Boolean.TRUE.equals(item.getBoolean("breaking"))
			|| Boolean.TRUE.equals(item.getBoolean("isFlash"))
			|| Boolean.TRUE.equals(item.getBoolean("important"));

		return MarketNewsItemVO.builder()
			.id(StringUtils.hasText(id) ? id : String.valueOf(Math.abs((title + ts).hashCode())))
			.title(title)
			.summary(cleanSummary)
			.content(cleanContent)
			.author(StringUtils.hasText(author) ? author : "FXStreet")
			.publishedAtUtc(ISO_UTC.format(Instant.ofEpochMilli(ts)))
			.publishedTimestamp(ts)
			.imageUrl(imageUrl)
			.coverVariant(pickCoverVariant(tagCodes, id))
			.tags(tags)
			.tagCodes(tagCodes)
			.breaking(breaking)
			.sourceUrl(firstNonBlank(item.getString("url"), item.getString("link"), item.getString("fullUrl")))
			.build();
	}

	private String executeGet(String url) {
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
		Map<String, String> headers = new LinkedHashMap<>();
		headers.put("Accept", "application/json");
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
			throw new IllegalStateException("FXStreet News API returned HTTP " + response.statusCode() + " for " + url);
		}
		return response.body();
	}

	private String resolveBearerToken() {
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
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
				+ "&scope=" + urlEncode(StringUtils.hasText(cfg.getScope()) ? cfg.getScope() : "news");

			Map<String, String> headers = new LinkedHashMap<>();
			headers.put("Content-Type", "application/x-www-form-urlencoded");
			headers.put("Accept", "application/json");
			HttpResponseData tokenResp = sendRequest("POST", cfg.getTokenUrl(), headers, formBody);
			if (tokenResp.statusCode() < 200 || tokenResp.statusCode() >= 300) {
				throw new IllegalStateException("FXStreet News OAuth2 token request failed with HTTP " + tokenResp.statusCode());
			}
			JSONObject tokenJson = JSON.parseObject(tokenResp.body());
			String accessToken = tokenJson != null ? tokenJson.getString("access_token") : null;
			long expiresInSec = tokenJson != null && tokenJson.getLong("expires_in") != null
				? tokenJson.getLong("expires_in")
				: 3600L;
			if (!StringUtils.hasText(accessToken)) {
				throw new IllegalStateException("FXStreet News OAuth2 response missing access_token");
			}
			cachedAccessToken = accessToken;
			tokenExpiresAtEpochMillis = System.currentTimeMillis() + Math.max(120L, expiresInSec) * 1000L;
			return cachedAccessToken;
		} finally {
			tokenLock.unlock();
		}
	}

	private boolean hasOAuthCredentials() {
		MarketNewsProperties.FxStreetNewsProperties cfg = properties.getFxstreet();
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
			throw new IllegalStateException("FXStreet News HTTP call interrupted", ex);
		} catch (IOException ex) {
			throw new IllegalStateException("FXStreet News HTTP call failed: " + ex.getMessage(), ex);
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
		String def = properties.getFxstreet().getDefaultCulture();
		return StringUtils.hasText(def) ? def : "zh-CN";
	}

	private static String extractAuthor(JSONObject item) {
		Object authorObj = item.get("author");
		if (authorObj instanceof JSONObject obj) {
			return firstNonBlank(obj.getString("name"), obj.getString("fullName"));
		}
		return firstNonBlank(item.getString("authorName"), item.getString("author"));
	}

	private static String extractImageUrl(JSONObject item) {
		Object img = item.get("image");
		if (img instanceof JSONObject obj) {
			return firstNonBlank(obj.getString("url"), obj.getString("thumbnailUrl"));
		}
		return firstNonBlank(item.getString("imageUrl"), item.getString("thumbnailUrl"), item.getString("image"));
	}

	private static List<String> extractTags(JSONObject item) {
		JSONArray arr = item.getJSONArray("tags");
		if (arr == null || arr.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> tags = new ArrayList<>(arr.size());
		for (int i = 0; i < arr.size(); i++) {
			Object entry = arr.get(i);
			if (entry instanceof JSONObject obj) {
				String name = firstNonBlank(obj.getString("name"), obj.getString("title"), obj.getString("label"));
				if (StringUtils.hasText(name)) {
					tags.add(name);
				}
			} else if (entry != null) {
				String s = String.valueOf(entry).trim();
				if (StringUtils.hasText(s)) {
					tags.add(s);
				}
			}
		}
		return tags;
	}

	private static List<String> inferTagCodes(List<String> tags, String text) {
		String hay = (String.join(" ", tags) + " " + (text != null ? text : "")).toUpperCase(Locale.ROOT);
		List<String> codes = new ArrayList<>();
		if (hay.contains("EUR/USD") || hay.contains("EURUSD") || hay.contains("欧元/美元")) codes.add("EURUSD");
		if (hay.contains("GBP/USD") || hay.contains("GBPUSD") || hay.contains("英镑/美元")) codes.add("GBPUSD");
		if (hay.contains("USD/JPY") || hay.contains("USDJPY") || hay.contains("美元/日元")) codes.add("USDJPY");
		if (hay.contains("AUD/USD") || hay.contains("AUDUSD") || hay.contains("澳元/美元")) codes.add("AUDUSD");
		if (hay.contains("USD/CAD") || hay.contains("USDCAD") || hay.contains("美元/加元")) codes.add("USDCAD");
		if (hay.contains("DXY") || hay.contains("DOLLAR INDEX") || hay.contains("美元指数")) codes.add("DXY");
		return codes;
	}

	private static String pickCoverVariant(List<String> tagCodes, String id) {
		if (tagCodes.contains("DXY")) return "coins";
		if (tagCodes.contains("EURUSD") || tagCodes.contains("GBPUSD")) return "bank";
		int h = id != null ? Math.abs(id.hashCode()) % 4 : 0;
		return switch (h) {
			case 0 -> "coins";
			case 1 -> "speaker";
			case 2 -> "bank";
			default -> "commodity";
		};
	}

	private static String stripHtml(String raw) {
		if (!StringUtils.hasText(raw)) {
			return "";
		}
		return raw
			.replaceAll("(?i)<br\\s*/?>", "\n")
			.replaceAll("(?i)</p>", "\n\n")
			.replaceAll("<[^>]+>", " ")
			.replace("&nbsp;", " ")
			.replace("&amp;", "&")
			.replace("&quot;", "\"")
			.replace("&#39;", "'")
			.replaceAll("[ \\t]+", " ")
			.replaceAll("\\n{3,}", "\n\n")
			.trim();
	}

	private static String truncateSummary(String text, int maxLen) {
		if (!StringUtils.hasText(text) || text.length() <= maxLen) {
			return text;
		}
		return text.substring(0, maxLen).trim() + "...";
	}

	private static long parseTimestamp(String raw) {
		if (!StringUtils.hasText(raw)) {
			return System.currentTimeMillis();
		}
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
