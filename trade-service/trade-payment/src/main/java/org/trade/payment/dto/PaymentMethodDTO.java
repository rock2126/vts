package org.trade.payment.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.FundsTypeTypeEnum;
import org.trade.payment.enums.LanguageEnum;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "出入金方式", description = "出入金方式")
public class PaymentMethodDTO {

	@ApiModelProperty(value = "资金类型")
	@NotNull(message = "{param.not_null}")
	private FundsTypeTypeEnum fundsType;

	@ApiModelProperty(value = "多语言类型CODE编码")
	@NotNull(message = "{param.not_null}")
	private LanguageEnum language;
}
