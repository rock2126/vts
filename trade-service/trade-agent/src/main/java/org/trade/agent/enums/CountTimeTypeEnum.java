package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum CountTimeTypeEnum {

	WEEK(1, "周"),
	MONTH(3, "月"),
	HALFMONTH(2, "半月"),
	TODAY(4, "今天");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private CountTimeTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
