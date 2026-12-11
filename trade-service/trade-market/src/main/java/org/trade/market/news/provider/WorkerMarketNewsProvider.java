package org.trade.market.news.provider;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.insights.InsightsWorkerHttpClient;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.vo.MarketNewsItemVO;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Market news adapter backed by the self-hosted Cloudflare Worker aggregator.
 */
@Component
@RequiredArgsConstructor
public class WorkerMarketNewsProvider implements MarketNewsProvider {

	public static final String CODE = "worker";

	private final InsightsWorkerHttpClient workerClient;

	@Override
	public String getCode() {
		return CODE;
	}

	@Override
	public boolean isConfigured() {
		return workerClient.isConfigured();
	}

	@Override
	public List<MarketNewsItemVO> fetchNews(MarketNewsQuery query) {
		String lang = query != null && StringUtils.hasText(query.getLang()) ? query.getLang().trim() : "zh-CN";
		Map<String, String> params = new LinkedHashMap<>();
		params.put("lang", lang);
		if (query != null) {
			if (StringUtils.hasText(query.getKeyword())) {
				params.put("q", query.getKeyword().trim());
			}
			if (StringUtils.hasText(query.getSentiment())) {
				params.put("sentiment", query.getSentiment().trim().toLowerCase());
			}
			if (StringUtils.hasText(query.getTier())) {
				params.put("tier", query.getTier().trim().toLowerCase());
			}
		}

		JSONObject envelope = workerClient.getEnvelope("/api/v1/news/articles", params);
		JSONArray data = envelope.getJSONArray("data");
		if (data == null || data.isEmpty()) {
			return Collections.emptyList();
		}
		return data.toJavaList(MarketNewsItemVO.class);
	}

	@Override
	public MarketNewsItemVO fetchNewsDetail(String id, String lang) {
		String safeLang = StringUtils.hasText(lang) ? lang.trim() : "zh-CN";
		Map<String, String> params = new LinkedHashMap<>();
		params.put("lang", safeLang);

		String encodedId = URLEncoder.encode(id, StandardCharsets.UTF_8);
		JSONObject envelope = workerClient.getEnvelope("/api/v1/news/articles/" + encodedId, params);
		JSONObject data = envelope.getJSONObject("data");
		return data != null ? data.toJavaObject(MarketNewsItemVO.class) : null;
	}
}
