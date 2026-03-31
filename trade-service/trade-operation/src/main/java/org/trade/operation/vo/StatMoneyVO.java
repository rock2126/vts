package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/31.
 */
@Data
@Schema(description = "金额统计", description = "金额统计")
public class StatMoneyVO {

	@Schema(description = "净余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netBalance;

	@Schema(description = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@Schema(description = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@Schema(description = "总出金退回")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdrawBack;

	@Schema(description = "总赠金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalGive;

	@Schema(description = "划转")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalTransfer;

	public StatMoneyVO(){
		this.totalWithdrawBack=BigDecimal.ZERO;
		this.totalWithdraw=BigDecimal.ZERO;
	}

}
