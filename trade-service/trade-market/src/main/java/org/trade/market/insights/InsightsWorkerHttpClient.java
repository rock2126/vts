package org.trade.market.insights;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Thin HTTP client for calling the self-hosted Cloudflare Worker insights aggregator.
 */
@Slf4j
@Component
public class InsightsWorkerHttpClient {

	private final InsightsWorkerProperties properties;
	private final HttpClient httpClient;

	public InsightsWorkerHttpClient(InsightsWorkerProperties properties) {
		this.properties = properties;
		HttpClient.Builder builder = HttpClient.newBuilder()
			.version(HttpClient.Version.HTTP_1_1)
			.connectTimeout(Duration.ofMillis(Math.max(2000L, properties.getTimeoutMillis())))
			.followRedirects(HttpClient.Redirect.NORMAL);
		if (StringUtils.hasText(properties.getProxyUrl())) {
			URI proxyUri = URI.create(properties.getProxyUrl().trim());
			int port = proxyUri.getPort() > 0 ? proxyUri.getPort() : ("https".equalsIgnoreCase(proxyUri.getScheme()) ? 443 : 80);
			if (StringUtils.hasText(proxyUri.getHost())) {
				builder.proxy(ProxySelector.of(new InetSocketAddress(proxyUri.getHost(), port)));
			}
		}
		this.httpClient = builder.build();
	}

	public boolean isConfigured() {
		return StringUtils.hasText(properties.getBaseUrl());
	}

	public JSONObject getEnvelope(String path, Map<String, String> queryParams) {
		if (!isConfigured()) {
			throw new IllegalStateException("Insights Worker base-url is not configured");
		}
		String base = properties.getBaseUrl().trim().replaceAll("/+$", "");
		String cleanPath = path.startsWith("/") ? path : "/" + path;
		String query = buildQueryString(queryParams);
		URI uri = URI.create(query.isEmpty() ? base + cleanPath : base + cleanPath + "?" + query);

		String requestId = UUID.randomUUID().toString();
		long timeoutMs = Math.max(2000L, properties.getTimeoutMillis());
		HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
			.GET()
			.timeout(Duration.ofMillis(timeoutMs))
			.header("Accept", "application/json")
			.header("X-Request-Id", requestId);

		if (StringUtils.hasText(properties.getApiToken())) {
			builder.header("X-Aggregator-Token", properties.getApiToken().trim());
		}

		try {
			HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			if (response.statusCode() < 200 || response.statusCode() >= 300) {
				throw new IllegalStateException(
					"Insights Worker returned HTTP " + response.statusCode() + " for " + cleanPath + " (requestId=" + requestId + ")"
				);
			}
			JSONObject envelope = JSON.parseObject(response.body());
			if (envelope == null || envelope.getIntValue("code") != 0) {
				String msg = envelope != null ? envelope.getString("msg") : "empty response";
				throw new IllegalStateException("Insights Worker error for " + cleanPath + ": " + msg);
			}
			return envelope;
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Insights Worker request interrupted for " + cleanPath, ex);
		} catch (IOException ex) {
			throw new IllegalStateException("Insights Worker request failed for " + cleanPath + ": " + ex.getMessage(), ex);
		}
	}

	private static String buildQueryString(Map<String, String> params) {
		if (params == null || params.isEmpty()) {
			return "";
		}
		return params.entrySet().stream()
			.filter(entry -> StringUtils.hasText(entry.getKey()) && StringUtils.hasText(entry.getValue()))
			.map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8)
				+ "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
			.collect(Collectors.joining("&"));
	}
}
