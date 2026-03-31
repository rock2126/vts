package org.trade.agent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CommissionDataVO {
	@Schema(description = "时间")
	private String date;

	@Schema(description = "佣金")
	private BigDecimal amount;

	public CommissionDataVO(String date, BigDecimal amount) {
		this.date = date;
		this.amount = amount;
	}

}
