package org.trade.market.calendar.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Standardized economic calendar list response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "财经日历事件列表响应")
public class EconomicCalendarListResponseVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "当前生效的数据源适配器代码")
	private String provider;

	@Schema(description = "是否降级为本地演示数据")
	private Boolean fallback;

	@Schema(description = "服务端当前时间戳（毫秒）")
	private Long serverTime;

	@Schema(description = "事件列表")
	private List<EconomicCalendarEventVO> items;
}
