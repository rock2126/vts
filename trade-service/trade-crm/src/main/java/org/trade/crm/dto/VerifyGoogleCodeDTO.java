package org.trade.crm.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class VerifyGoogleCodeDTO {

	@ApiModelProperty(value = "谷歌验证码")
	@NotBlank(message = "谷歌验证码不能为空")
	private String googleCode;
}
