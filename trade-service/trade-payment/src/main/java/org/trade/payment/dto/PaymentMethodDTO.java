package org.trade.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.enums.FundsTypeTypeEnum;
import org.trade.payment.enums.LanguageEnum;

import jakarta.validation.constraints.NotNull;

@Data
@Schema(description = "出入金方式", description = "出入金方式")
public class PaymentMethodDTO {

	@Schema(description = "资金类型")
	@NotNull(message = "{param.not_null}")
	private FundsTypeTypeEnum fundsType;

	@Schema(description = "多语言类型CODE编码")
	@NotNull(message = "{param.not_null}")
	private LanguageEnum language;
}
