package org.trade.market.calendar.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Single historical point for actual vs forecast comparison chart.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "财经事件历史对比数据点")
public class EconomicCalendarHistoryPointVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "历史实例ID")
	private String id;

	@Schema(description = "发布时间（UTC ISO-8601）")
	private String dateUtc;

	@Schema(description = "发布时间戳（毫秒）")
	private Long timestamp;

	@Schema(description = "实际数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double actual;

	@Schema(description = "预测数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double forecast;

	@Schema(description = "前值数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double previous;

	@Schema(description = "实际展示值")
	private String displayActual;

	@Schema(description = "预测展示值")
	private String displayForecast;

	@Schema(description = "前值展示值")
	private String displayPrevious;

	@Schema(description = "数值单位")
	private String unit;

	@Schema(description = "周期标签")
	private String period;
}
