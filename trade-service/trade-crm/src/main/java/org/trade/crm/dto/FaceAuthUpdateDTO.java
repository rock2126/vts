package org.trade.crm.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
public class FaceAuthUpdateDTO {


	@Schema(description = "业务token")
	@NotBlank(message = "{param.not_null}")
	private String BizToken;

}
