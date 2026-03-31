package org.trade.crm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class FaceAuthDTO {


	@Schema(description = "身份证号")
	private String idCard;

	@Schema(description = "姓名")
	private String name;

	@NotBlank(message = "{param.not_null}")
	@Schema(description = "人脸识别后跳传的URL")
	private String redirectUrl;
}
