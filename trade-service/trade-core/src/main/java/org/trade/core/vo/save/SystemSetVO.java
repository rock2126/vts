package org.trade.core.vo.save;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 系统设置
 */
@Data
@Schema(description = "系统设置", description = "系统设置")
public class SystemSetVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易系统时区
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "交易系统时区", requiredMode = Schema.RequiredMode.REQUIRED)
	private String timeZone;

	/**
	 * 启用夏令时
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "启用夏令时", requiredMode = Schema.RequiredMode.REQUIRED)
	private String daylightTime;

	/**
	 * 日结
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "日结", requiredMode = Schema.RequiredMode.REQUIRED)
	private String daily;
}
