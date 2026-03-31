package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/10/25.
 */
@Data
@Schema(description = "平台交易额", description = "平台交易额")
public class SymbolGVMVO {

	@Schema(description = "交易品种")
	private String symbol;

	@Schema(description = "总交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@Schema(description = "总交易额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal gvm;

}
