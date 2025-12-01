package org.springblade.core.log.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * Log日志查询
 */
@Data
@ApiModel(value = "Log日志查询", description = "Log日志查询")
public class LogSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 服务ID
	 */
	@ApiModelProperty(value = "服务ID")
	private String serviceId;

	/**
	 * 服务器名
	 */
	@ApiModelProperty(value = "服务器名")
	private String serverHost;

	/**
	 * 服务器IP地址
	 */
	@ApiModelProperty(value = "服务器IP地址")
	private String serverIp;

	/**
	 * 日志类型
	 */
	@ApiModelProperty(value = "日志类型")
	private String type;

	/**
	 * 日志标题
	 */
	@ApiModelProperty(value = "日志标题")
	private String title;

	/**
	 * 请求URI
	 */
	@ApiModelProperty(value = "请求URI")
	private String requestUri;

	/**
	 * 客户端
	 */
	@ApiModelProperty(value = "客户端")
	private String client;

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private String startTime;

	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private String endTime;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String createBy;

}
