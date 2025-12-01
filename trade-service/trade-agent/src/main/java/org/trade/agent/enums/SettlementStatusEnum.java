package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum SettlementStatusEnum {
	/**
	 *
	 */
	SETTLED(1, "已结算"),
	UNSETTLED(0, "未结算");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private SettlementStatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
