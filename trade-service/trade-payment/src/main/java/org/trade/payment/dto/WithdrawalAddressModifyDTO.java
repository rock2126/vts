package org.trade.payment.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "WithdrawalAddressModifyDTO", description = "WithdrawalAddressModifyDTO")
public class WithdrawalAddressModifyDTO {

	@ApiModelProperty(value = "id")
	@NotNull(message = "{param.not_null}")
	private Long id;

	@ApiModelProperty(value = "备注")
	@NotNull(message = "{param.not_null}")
	private String remark;
}
