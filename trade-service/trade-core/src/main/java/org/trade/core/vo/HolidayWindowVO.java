package org.trade.core.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 合并后的生效假期时间窗口（UTC epoch ms，左闭右开 [startTime, endTime)）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HolidayWindowVO implements Serializable {
	private static final long serialVersionUID = 1L;

	@Schema(description = "假期开始时间（UTC 毫秒时间戳）")
	private long startTime;

	@Schema(description = "假期结束时间（UTC 毫秒时间戳）")
	private long endTime;
}
