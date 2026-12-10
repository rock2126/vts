package org.trade.market.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.service.EconomicCalendarService;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarListResponseVO;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Economic calendar public API controller.
 * Exposed under {@code marketApi/public/**} so gateway allows direct client access.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("marketApi/public/economic-calendar")
@Tag(name = "财经日历接口")
public class EconomicCalendarApiController extends BladeController {

	private final EconomicCalendarService economicCalendarService;

	@GetMapping("/events")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "查询财经日历事件列表", description = "按UTC时间区间、国家、影响力级别、事件类型与关键词查询财经日历")
	public R<EconomicCalendarListResponseVO> events(
		@Parameter(description = "开始时间（UTC ISO-8601）") @RequestParam(required = false) String fromUtc,
		@Parameter(description = "结束时间（UTC ISO-8601）") @RequestParam(required = false) String toUtc,
		@Parameter(description = "国家代码（逗号分隔，如 US,CN,EA）") @RequestParam(required = false) String countries,
		@Parameter(description = "影响力级别（逗号分隔：1低,2中,3高）") @RequestParam(required = false) String impacts,
		@Parameter(description = "事件类型：all | economic | holiday") @RequestParam(required = false, defaultValue = "all") String eventType,
		@Parameter(description = "事件名称搜索关键词") @RequestParam(required = false) String keyword,
		@Parameter(description = "语言代码（如 zh-CN, en-US）") @RequestParam(required = false, defaultValue = "zh-CN") String lang
	) {
		EconomicCalendarQuery query = new EconomicCalendarQuery();
		query.setFromUtc(fromUtc);
		query.setToUtc(toUtc);
		query.setCountries(parseStringCsv(countries));
		query.setImpacts(parseIntCsv(impacts));
		query.setEventType(eventType);
		query.setKeyword(keyword);
		query.setLang(lang);
		return R.data(economicCalendarService.queryEvents(query));
	}

	@GetMapping("/events/{eventId}/detail")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "查询财经事件详情与历史对比数据", description = "返回事件描述以及历史实际值 vs 预测值时间序列")
	public R<EconomicCalendarDetailVO> eventDetail(
		@Parameter(description = "事件主ID (eventId)", required = true) @PathVariable("eventId") String eventId,
		@Parameter(description = "事件实例ID (eventDateId)") @RequestParam(required = false) String eventDateId,
		@Parameter(description = "语言代码（如 zh-CN, en-US）") @RequestParam(required = false, defaultValue = "zh-CN") String lang
	) {
		return R.data(economicCalendarService.queryEventDetail(eventId, eventDateId, lang));
	}

	@GetMapping("/meta")
	@ApiOperationSupport(order = 30)
	@Operation(summary = "查询财经日历适配器元信息", description = "查看当前生效的数据源适配器与就绪状态")
	public R<Map<String, Object>> meta() {
		return R.data(economicCalendarService.getProviderMeta());
	}

	private static List<String> parseStringCsv(String csv) {
		if (!StringUtils.hasText(csv)) {
			return Collections.emptyList();
		}
		return Arrays.stream(csv.split(","))
			.map(String::trim)
			.filter(StringUtils::hasText)
			.collect(Collectors.toList());
	}

	private static List<Integer> parseIntCsv(String csv) {
		if (!StringUtils.hasText(csv)) {
			return Collections.emptyList();
		}
		return Arrays.stream(csv.split(","))
			.map(String::trim)
			.filter(StringUtils::hasText)
			.map(s -> {
				try {
					return Integer.parseInt(s);
				} catch (NumberFormatException ex) {
					return null;
				}
			})
			.filter(i -> i != null && i >= 1 && i <= 3)
			.collect(Collectors.toList());
	}
}
