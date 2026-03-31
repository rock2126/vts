package org.springblade.core.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 通用日志查询
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "通用日志查询", description = "通用日志查询")
public class LogUsualSearchVO  extends LogSearchVO {
	private static final long serialVersionUID = 1L;

	/**
	 * 日志ID
	 */
	@Schema(description = "日志ID")
	private String logId;

	/**
	 * 日志级别
	 */
	@Schema(description = "日志级别")
	private String logLevel;

	/**
	 * 日志数据
	 */
	@Schema(description = "日志数据")
	private String logData;

}
