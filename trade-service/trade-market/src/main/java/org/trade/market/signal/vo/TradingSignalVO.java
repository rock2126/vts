package org.trade.market.signal.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Standardized trading signal card view object (Trading Central Technical Views model).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "交易信号条目")
public class TradingSignalVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "信号唯一ID")
	private String id;

	@Schema(description = "品种显示名称（如 GBP/USD, Dax, BTC/USD）")
	private String symbol;

	@Schema(description = "交易终端跳转用的标准品种代码（如 GBPUSD, GER40, BTCUSD）")
	private String tradeSymbol;

	@Schema(description = "资产分类：forex | crypto | stocks | indices | commodities")
	private String category;

	@Schema(description = "分析周期标签（如 30 MIN, DAILY, INTRADAY）")
	private String timeframe;

	@Schema(description = "发布时间（UTC ISO-8601）")
	private String publishedAtUtc;

	@Schema(description = "发布时间戳（毫秒）")
	private Long publishedTimestamp;

	@Schema(description = "发布原文时间标签（如 Thursday, December 10, 2026 11:30:18 PM UTC）")
	private String publishedLabel;

	@Schema(description = "方向：bullish=看涨，bearish=看跌")
	private String direction;

	@Schema(description = "预期动向文案（如 11 - 28 PIPS 或 3.84%）")
	private String expectedMove;

	@Schema(description = "目标位格式化文本（如 1.2879, 24,800）")
	private String targetPrice;

	@Schema(description = "转折位格式化文本（如 1.2976, 26,600）")
	private String pivotPrice;

	@Schema(description = "当前参考价格")
	private String currentPrice;

	@Schema(description = "阻力位列表（从低到高：[R1, R2]）")
	private List<String> resistances;

	@Schema(description = "支撑位列表（从高到低：[S1, S2]）")
	private List<String> supports;

	@Schema(description = "价格小数位数")
	private Integer decimals;

	@Schema(description = "X轴底部刻度标签（如 Dec 14 或 Oct / Nov / Dec）")
	private List<String> xLabels;

	@Schema(description = "可选：上游直接返回的技术分析图表URL")
	private String chartImageUrl;

	@Schema(description = "首选策略说明")
	private String preferredScenario;

	@Schema(description = "备选策略说明")
	private String alternativeScenario;

	@Schema(description = "研究署名（如 Research © 2026 Trading Central）")
	private String attribution;
}
