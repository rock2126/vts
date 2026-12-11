package org.trade.market.calendar.provider;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;
import org.trade.market.calendar.vo.EconomicCalendarHistoryPointVO;
import org.trade.market.insights.InsightsWorkerHttpClient;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Economic calendar adapter backed by the self-hosted Cloudflare Worker aggregator.
 */
@Component
@RequiredArgsConstructor
public class WorkerEconomicCalendarProvider implements EconomicCalendarProvider {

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
	public List<EconomicCalendarEventVO> fetchEvents(EconomicCalendarQuery query) {
		LocalDate today = LocalDate.now(ZoneOffset.UTC);
		String fromUtc = query != null && StringUtils.hasText(query.getFromUtc())
			? query.getFromUtc().trim()
			: today.atStartOfDay(ZoneOffset.UTC).toInstant().toString();
		String toUtc = query != null && StringUtils.hasText(query.getToUtc())
			? query.getToUtc().trim()
			: today.atTime(23, 59, 59).toInstant(ZoneOffset.UTC).toString();
		String lang = query != null && StringUtils.hasText(query.getLang()) ? query.getLang().trim() : "zh-CN";

		Map<String, String> params = new LinkedHashMap<>();
		params.put("from", fromUtc);
		params.put("to", toUtc);
		params.put("lang", lang);

		JSONObject envelope = workerClient.getEnvelope("/api/v1/calendar/events", params);
		JSONArray data = envelope.getJSONArray("data");
		if (data == null || data.isEmpty()) {
			return Collections.emptyList();
		}
		return data.toJavaList(EconomicCalendarEventVO.class);
	}

	@Override
	public EconomicCalendarDetailVO fetchEventDetail(String eventId, String eventDateId, String lang) {
		String safeLang = StringUtils.hasText(lang) ? lang.trim() : "zh-CN";
		Map<String, String> params = new LinkedHashMap<>();
		if (StringUtils.hasText(eventDateId)) {
			params.put("eventDateId", eventDateId.trim());
		}
		params.put("lang", safeLang);

		String encodedEventId = URLEncoder.encode(eventId, StandardCharsets.UTF_8);
		JSONObject envelope = workerClient.getEnvelope("/api/v1/calendar/events/" + encodedEventId + "/detail", params);
		JSONObject data = envelope.getJSONObject("data");
		JSONObject meta = envelope.getJSONObject("meta");
		String selectedAdapter = meta != null && StringUtils.hasText(meta.getString("selectedAdapter"))
			? CODE + ":" + meta.getString("selectedAdapter")
			: CODE;

		if (data == null) {
			return EconomicCalendarDetailVO.builder()
				.provider(selectedAdapter)
				.fallback(false)
				.history(Collections.emptyList())
				.build();
		}

		EconomicCalendarEventVO event = data.getObject("event", EconomicCalendarEventVO.class);
		JSONArray historyArr = data.getJSONArray("history");
		List<EconomicCalendarHistoryPointVO> history = historyArr != null
			? historyArr.toJavaList(EconomicCalendarHistoryPointVO.class)
			: Collections.emptyList();

		return EconomicCalendarDetailVO.builder()
			.provider(selectedAdapter)
			.fallback(meta != null && Boolean.TRUE.equals(meta.getBoolean("fallbackUsed")))
			.event(event)
			.description(data.getString("description"))
			.source(data.getString("source"))
			.unit(data.getString("unit"))
			.history(history)
			.build();
	}
}
