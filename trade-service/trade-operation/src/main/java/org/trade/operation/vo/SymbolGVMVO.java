package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/10/25.
 */
@Data
@ApiModel(value = "平台交易额", description = "平台交易额")
public class SymbolGVMVO {

	@ApiModelProperty(value = "交易品种")
	private String symbol;

	@ApiModelProperty(value = "总交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@ApiModelProperty(value = "总交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal gvm;

}
