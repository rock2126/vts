package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum SettlementAccountEnum {
	/**
	 *  	@ApiModelProperty(value = "结算到账账户 (0: MT账户, 1: 平台钱包)")
	 */
	MT(0, "MT"),
	PLATFORM(1, "平台钱包");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private SettlementAccountEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
