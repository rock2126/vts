package org.trade.crm.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class VerifySecretDTO {

	@ApiModelProperty(value = "用户ID不能为空")
	@NotNull(message = "用户ID不能为空")
	private Long userId;

	@ApiModelProperty(value = "谷歌验证码")
	@NotBlank(message = "谷歌验证码不能为空")
	private String googleCode;

	@ApiModelProperty(value = "秘钥")
	@NotBlank(message = "秘钥不能为空")
	private String secret;
}
