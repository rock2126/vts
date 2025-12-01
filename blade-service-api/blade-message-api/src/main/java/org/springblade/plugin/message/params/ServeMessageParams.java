package org.springblade.plugin.message.params;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 消息详情表实体类
 *
 * @author weikun
 * @since 2021-05-08
 */
@Data
@ApiModel(value = "Message接收参数", description = "Message接收参数")
public class ServeMessageParams {

	private static final long serialVersionUID = 1L;

	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String content;


	/**
	 * 路由键
	 */
	@ApiModelProperty(value = "路由键")
	private String routingKey;



}
