package org.trade.crm.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FaceAuthDTO {


	@ApiModelProperty(value = "身份证号")
	private String idCard;

	@ApiModelProperty(value = "姓名")
	private String name;

	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "人脸识别后跳传的URL")
	private String redirectUrl;
}
