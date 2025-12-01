package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WithdrawFrequencyEnum {
	/**
	 *   (0: 一天一次, 1: 一周一次, 2: 每月一次)")
	 */
	DAYONE(0, "一天一次"),

	MONTHONE(2, "每月一次"),
	WEEKONE(1, "一周一次");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WithdrawFrequencyEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
