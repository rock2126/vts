package org.springblade.resource.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 发送模版短信
 * @author Ricky
 * @since 2020-02-23
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "发送模版短信 对象", description = "发送模版短信")
public class TemplateSmsVO implements Serializable {
    private static final long serialVersionUID = 1L;

	/**
	 * 收件人
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "收件人")
	private String toSms;

	/**
	 * 模版code
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "模版code")
	private String templateCode;

	/**
	 * 模版参数
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "模版参数")
	private String templateParam;

	/**
	 * 语言
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "语言")
	private String language;

}
