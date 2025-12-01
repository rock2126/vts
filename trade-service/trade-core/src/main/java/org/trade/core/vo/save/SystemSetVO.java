package org.trade.core.vo.save;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 系统设置
 */
@Data
@ApiModel(value = "系统设置", description = "系统设置")
public class SystemSetVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易系统时区
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "交易系统时区", required = true)
	private String timeZone;

	/**
	 * 启用夏令时
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "启用夏令时", required = true)
	private String daylightTime;

	/**
	 * 日结
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "日结", required = true)
	private String daily;
}
