package org.trade.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
@Schema(description = "WithdrawalAddressModifyDTO", description = "WithdrawalAddressModifyDTO")
public class WithdrawalAddressModifyDTO {

	@Schema(description = "id")
	@NotNull(message = "{param.not_null}")
	private Long id;

	@Schema(description = "备注")
	@NotNull(message = "{param.not_null}")
	private String remark;
}
