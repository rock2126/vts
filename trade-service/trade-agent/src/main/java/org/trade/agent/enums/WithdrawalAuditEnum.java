package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WithdrawalAuditEnum {
	/**
	 *  `status` refuseOrPass
	 */
	REFUSE(0, "拒绝"),
	PASS(1, "通过");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WithdrawalAuditEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
