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
 * Standardized economic calendar event occurrence view object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "财经日历事件项")
public class EconomicCalendarEventVO implements Serializable {

	private static final long serialVersionUID = 1L;

	@Schema(description = "事件实例唯一ID (eventDateId)")
	private String id;

	@Schema(description = "周期事件主ID (eventId，用于查询历史数据与详情)")
	private String eventId;

	@Schema(description = "事件名称")
	private String name;

	@Schema(description = "统计周期标签（如 四季度、10月、12月/05）")
	private String period;

	@Schema(description = "国家或地区代码（如 US, EA, CN, GB, CH, ZA）")
	private String countryCode;

	@Schema(description = "国家或地区名称")
	private String countryName;

	@Schema(description = "关联货币代码（如 USD, EUR, CNY）")
	private String currencyCode;

	@Schema(description = "发布时间（UTC ISO-8601）")
	private String dateUtc;

	@Schema(description = "发布时间戳（毫秒）")
	private Long timestamp;

	@Schema(description = "影响力级别：1=低，2=中，3=高")
	private Integer impact;

	@Schema(description = "事件类型：economic=财经事件，holiday=节假日")
	private String eventType;

	@Schema(description = "实际值（格式化展示文本）")
	private String actual;

	@Schema(description = "预测值（格式化展示文本）")
	private String forecast;

	@Schema(description = "前值（格式化展示文本）")
	private String previous;

	@Schema(description = "实际数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double actualNum;

	@Schema(description = "预测数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double forecastNum;

	@Schema(description = "前值数值")
	@JsonSerialize(nullsUsing = JsonNullSerializer.class)
	private Double previousNum;

	@Schema(description = "数值单位（如 %, K, M, B）")
	private String unit;

	@Schema(description = "事件描述")
	private String description;

	@Schema(description = "发布机构")
	private String source;

	@Schema(description = "是否支持查看历史对比图表")
	private Boolean hasHistory;
}
