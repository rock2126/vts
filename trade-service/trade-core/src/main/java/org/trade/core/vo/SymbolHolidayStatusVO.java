package org.trade.core.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 品种当前假期状态与未来合并假期窗口
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SymbolHolidayStatusVO implements Serializable {
	private static final long serialVersionUID = 1L;

	@Schema(description = "当前是否处于假期内（true=休市，false=非假期）")
	@JsonProperty("isHoliday")
	private Boolean isHoliday;

	@Schema(description = "当前合并假期结束时间（UTC 毫秒时间戳；非假期为 null）")
	private Long endTime;

	@Schema(description = "未来 35 天内（含当前跨 now 区间）合并后的生效假期窗口")
	private List<HolidayWindowVO> windows;
}
