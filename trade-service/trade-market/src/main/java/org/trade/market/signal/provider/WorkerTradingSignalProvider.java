package org.trade.market.signal.provider;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.insights.InsightsWorkerHttpClient;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.vo.TradingSignalVO;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Trading signal adapter backed by the self-hosted Cloudflare Worker aggregator.
 */
@Component
@RequiredArgsConstructor
public class WorkerTradingSignalProvider implements TradingSignalProvider {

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
	public List<TradingSignalVO> fetchSignals(TradingSignalQuery query) {
		String category = query != null && StringUtils.hasText(query.getCategory())
			? query.getCategory().trim().toLowerCase()
			: "all";
		String lang = query != null && StringUtils.hasText(query.getLang())
			? query.getLang().trim()
			: "zh-CN";

		Map<String, String> params = new LinkedHashMap<>();
		params.put("category", category);
		params.put("lang", lang);

		JSONObject envelope = workerClient.getEnvelope("/api/v1/signals", params);
		JSONArray data = envelope.getJSONArray("data");
		if (data == null || data.isEmpty()) {
			return Collections.emptyList();
		}
		return data.toJavaList(TradingSignalVO.class);
	}
}
