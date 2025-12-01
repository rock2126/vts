package org.trade.crm.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class FaceAuthUpdateDTO {


	@ApiModelProperty(value = "业务token")
	@NotBlank(message = "{param.not_null}")
	private String BizToken;

}
