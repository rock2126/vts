package org.trade.market.calendar.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Detailed event info with historical actual vs forecast series.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "财经事件详情与历史对比数据")
public class EconomicCalendarDetailVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "数据源适配器代码")
	private String provider;

	@Schema(description = "是否降级为本地演示数据")
	private Boolean fallback;

	@Schema(description = "事件基础信息")
	private EconomicCalendarEventVO event;

	@Schema(description = "事件详细描述")
	private String description;

	@Schema(description = "发布机构")
	private String source;

	@Schema(description = "图表数值单位")
	private String unit;

	@Schema(description = "历史对比序列（按时间升序）")
	private List<EconomicCalendarHistoryPointVO> history;
}
