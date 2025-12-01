package org.trade.crm.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ResetGoogleDTO {

	@ApiModelProperty(value = "用户ID")
	private Long userId;
}
