package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum MoneyTypeEnum {

	USD("USD", "美元");

	@EnumValue
	private final String type;
	private final String desc;
	@JsonValue
	public String getType() {
		return this.type;
	}

	public String getDesc() {
		return this.desc;
	}

	private MoneyTypeEnum(final String type, final String desc) {
		this.type = type;
		this.desc = desc;
	}
}
