package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 发送模版邮件
 * @author Ricky
 * @since 2020-02-23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "发送模版邮件 对象", description = "发送模版邮件")
public class TemplateEmailVO implements Serializable {
    private static final long serialVersionUID = 1L;

	/**
	 * 收件人
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "收件人")
	private String toEmail;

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

	/**
	 * 语言
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "语言")
	private String language;

}
