package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/8/31.
 */
@Data
@ApiModel(value = "金额统计", description = "金额统计")
public class StatMoneyVO {

	@ApiModelProperty(value = "净余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netBalance;

	@ApiModelProperty(value = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@ApiModelProperty(value = "总出金退回")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdrawBack;

	@ApiModelProperty(value = "总赠金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalGive;

	@ApiModelProperty(value = "划转")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalTransfer;

	public StatMoneyVO(){
		this.totalWithdrawBack=BigDecimal.ZERO;
		this.totalWithdraw=BigDecimal.ZERO;
	}

}
