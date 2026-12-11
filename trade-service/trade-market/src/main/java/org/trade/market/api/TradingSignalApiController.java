package org.trade.market.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.service.TradingSignalService;
import org.trade.market.signal.vo.TradingSignalListResponseVO;

import java.util.Map;

/**
 * Trading signals public API controller.
 * Exposed under {@code marketApi/public/**} so gateway allows direct client access.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("marketApi/public/trading-signals")
@Tag(name = "交易信号接口")
public class TradingSignalApiController extends BladeController {

	private final TradingSignalService tradingSignalService;

	@GetMapping("/list")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "查询交易信号列表", description = "按资产分类（外汇/加密货币/股票/指数/商品）与代码关键词查询交易信号")
	public R<TradingSignalListResponseVO> list(
		@Parameter(description = "资产分类：forex | crypto | stocks | indices | commodities | all")
		@RequestParam(required = false, defaultValue = "forex") String category,
		@Parameter(description = "代码或名称搜索关键词") @RequestParam(required = false) String keyword,
		@Parameter(description = "语言代码") @RequestParam(required = false, defaultValue = "zh-CN") String lang
	) {
		TradingSignalQuery query = new TradingSignalQuery();
		query.setCategory(category);
		query.setKeyword(keyword);
		query.setLang(lang);
		return R.data(tradingSignalService.querySignals(query));
	}

	@GetMapping("/meta")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "查询交易信号适配器元信息")
	public R<Map<String, Object>> meta() {
		return R.data(tradingSignalService.getProviderMeta());
	}
}
