package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TimeTypeEnum {

	DAY("day", "天"),
	MONTH("month", "月");

	@EnumValue
	private final String type;
	private final String name;

	public String getType() {
		return this.type;
	}

	public String getName() {
		return this.name;
	}

	private TimeTypeEnum(final String type, final String name) {
		this.type = type;
		this.name = name;
	}
}
