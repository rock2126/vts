package org.springblade.plugin.message.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 发送模版消息
 * @author Ricky
 * @since 2020-02-23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "发送模版消息 对象", description = "发送模版消息")
public class TemplateMessageVO implements Serializable {
    private static final long serialVersionUID = 1L;

	/**
	 * 收件人
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "收件人")
	private Long toUser;

	/**
	 * 模版code
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "模版code")
	private String templateCode;

	/**
	 * 模版参数
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "模版参数")
	private String templateParam;

}
