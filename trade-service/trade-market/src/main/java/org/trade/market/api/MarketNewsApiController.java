package org.trade.market.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.service.MarketNewsService;
import org.trade.market.news.vo.MarketNewsItemVO;
import org.trade.market.news.vo.MarketNewsListResponseVO;

import java.util.Map;

/**
 * Market news public API controller.
 * Exposed under {@code marketApi/public/**} so gateway allows direct client access.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("marketApi/public/news")
@Tag(name = "市场新闻接口")
public class MarketNewsApiController extends BladeController {

	private final MarketNewsService marketNewsService;

	@GetMapping("/list")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "分页查询市场新闻", description = "支持按标签、页码、每页条数与语言查询市场新闻流")
	public R<MarketNewsListResponseVO> list(
		@Parameter(description = "标签筛选（如 EURUSD, GBPUSD, USDJPY, AUDUSD, USDCAD, DXY 或中文标签）") @RequestParam(required = false) String tag,
		@Parameter(description = "历史关键词检索（由 Cloudflare D1 支撑）") @RequestParam(required = false) String keyword,
		@Parameter(description = "情绪筛选：bullish | bearish | neutral") @RequestParam(required = false) String sentiment,
		@Parameter(description = "来源分级筛选：official | wire | market") @RequestParam(required = false) String tier,
		@Parameter(description = "页码（从1开始）") @RequestParam(required = false, defaultValue = "1") Integer page,
		@Parameter(description = "每页条数") @RequestParam(required = false, defaultValue = "6") Integer pageSize,
		@Parameter(description = "语言代码（如 zh-CN, en-US）") @RequestParam(required = false, defaultValue = "zh-CN") String lang
	) {
		MarketNewsQuery query = new MarketNewsQuery();
		query.setTag(tag);
		query.setKeyword(keyword);
		query.setSentiment(sentiment);
		query.setTier(tier);
		query.setPage(page);
		query.setPageSize(pageSize);
		query.setLang(lang);
		return R.data(marketNewsService.queryNews(query));
	}

	@GetMapping("/{id}")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "查询市场新闻详情", description = "返回单篇市场新闻的完整正文")
	public R<MarketNewsItemVO> detail(
		@Parameter(description = "新闻ID", required = true) @PathVariable("id") String id,
		@Parameter(description = "语言代码") @RequestParam(required = false, defaultValue = "zh-CN") String lang
	) {
		return R.data(marketNewsService.queryNewsDetail(id, lang));
	}

	@GetMapping("/meta")
	@ApiOperationSupport(order = 30)
	@Operation(summary = "查询市场新闻适配器元信息")
	public R<Map<String, Object>> meta() {
		return R.data(marketNewsService.getProviderMeta());
	}
}
