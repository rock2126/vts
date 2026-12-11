package org.trade.market.news.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Standardized market news paginated list response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "市场新闻分页响应")
public class MarketNewsListResponseVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "当前生效的数据源适配器代码")
	private String provider;

	@Schema(description = "是否降级为本地演示数据")
	private Boolean fallback;

	@Schema(description = "当前页码（从1开始）")
	private Integer page;

	@Schema(description = "每页条数")
	private Integer pageSize;

	@Schema(description = "总条数")
	private Integer total;

	@Schema(description = "是否还有更多新闻")
	private Boolean hasMore;

	@Schema(description = "服务端当前时间戳（毫秒）")
	private Long serverTime;

	@Schema(description = "新闻列表")
	private List<MarketNewsItemVO> items;
}
