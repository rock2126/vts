package org.trade.market.news.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Standardized market news article item view object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "市场新闻条目")
public class MarketNewsItemVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "新闻唯一ID")
	private String id;

	@Schema(description = "新闻标题")
	private String title;

	@Schema(description = "新闻摘要")
	private String summary;

	@Schema(description = "新闻完整正文（多段以换行分隔）")
	private String content;

	@Schema(description = "作者或团队名称")
	private String author;

	@Schema(description = "发布时间（UTC ISO-8601）")
	private String publishedAtUtc;

	@Schema(description = "发布时间戳（毫秒）")
	private Long publishedTimestamp;

	@Schema(description = "封面缩略图地址（可空，前端支持主题封面兜底）")
	private String imageUrl;

	@Schema(description = "内建封面风格标识（无外部图片时使用）")
	private String coverVariant;

	@Schema(description = "标签列表")
	private List<String> tags;

	@Schema(description = "关联品种标签代码（如 EURUSD, GBPUSD, USDJPY, AUDUSD, USDCAD, DXY）")
	private List<String> tagCodes;

	@Schema(description = "是否为重要/快讯标红点新闻")
	private Boolean breaking;

	@Schema(description = "原文链接")
	private String sourceUrl;

	@Schema(description = "采集来源适配器标识（如 federal-reserve, ecb, boe, boj, sec, bea, wallstreetcn）")
	private String sourceAdapter;

	@Schema(description = "来源可信分级：official=央行/监管官方, wire=通讯社, market=垂直市场")
	private String sourceTier;

	@Schema(description = "情绪方向：bullish | bearish | neutral")
	private String sentiment;

	@Schema(description = "情绪评分（-1.0 到 1.0）")
	private Double sentimentScore;

	@Schema(description = "Cloudflare Workers AI 一句话市场影响解读")
	private String aiImpact;

	@Schema(description = "是否已完成 Cloudflare Workers AI 富化")
	private Boolean aiEnriched;
}
