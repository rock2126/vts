package org.trade.crm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class VerifyGoogleCodeDTO {

	@Schema(description = "谷歌验证码")
	@NotBlank(message = "谷歌验证码不能为空")
	private String googleCode;
}
