package org.trade.agent.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvitesVO {

	@Schema(description = "时间")
	private String date;

	@Schema(description = "人数")
	private Integer number;

	public InvitesVO(String date, Integer number) {
		this.date = date;
		this.number = number;
	}
}
