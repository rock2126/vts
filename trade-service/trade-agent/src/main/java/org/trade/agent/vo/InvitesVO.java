package org.trade.agent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvitesVO {

	@ApiModelProperty(value = "时间")
	private String date;

	@ApiModelProperty(value = "人数")
	private Integer number;

	public InvitesVO(String date, Integer number) {
		this.date = date;
		this.number = number;
	}
}
