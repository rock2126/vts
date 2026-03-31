package org.springblade.core.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * Log日志查询
 */
@Data
@Schema(description = "Log日志查询", description = "Log日志查询")
public class LogSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 服务ID
	 */
	@Schema(description = "服务ID")
	private String serviceId;

	/**
	 * 服务器名
	 */
	@Schema(description = "服务器名")
	private String serverHost;

	/**
	 * 服务器IP地址
	 */
	@Schema(description = "服务器IP地址")
	private String serverIp;

	/**
	 * 日志类型
	 */
	@Schema(description = "日志类型")
	private String type;

	/**
	 * 日志标题
	 */
	@Schema(description = "日志标题")
	private String title;

	/**
	 * 请求URI
	 */
	@Schema(description = "请求URI")
	private String requestUri;

	/**
	 * 客户端
	 */
	@Schema(description = "客户端")
	private String client;

	/**
	 * 开始时间
	 */
	@Schema(description = "开始时间")
	private String startTime;

	/**
	 * 结束时间
	 */
	@Schema(description = "结束时间")
	private String endTime;

	/**
	 * 操作人
	 */
	@Schema(description = "操作人")
	private String createBy;

}
