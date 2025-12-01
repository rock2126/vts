package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum RebateTypeEnum {
	/**
	 *  	@ApiModelProperty(value = "类型（0-固定金额；1-净入金百分比；2-手续费百分比；3-盈亏百分比）")
	 */
	FIXED_AMOUNT(0, "固定金额"),
	NET_DEPOSIT_PERCENTAGE(1, "净入金百分比"),
	FEE_PERCENTAGE(2, "手续费百分比"),
	PROFIT_LOSS_PERCENTAGE(3, "-盈亏百分比");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private RebateTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
