package org.trade.agent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CommissionDataVO {
	@ApiModelProperty(value = "时间")
	private String date;

	@ApiModelProperty(value = "佣金")
	private BigDecimal amount;

	public CommissionDataVO(String date, BigDecimal amount) {
		this.date = date;
		this.amount = amount;
	}

}
