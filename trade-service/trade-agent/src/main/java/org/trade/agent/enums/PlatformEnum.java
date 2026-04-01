package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PlatformEnum {

	VTS("VTS", "VTS");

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

	private PlatformEnum(final String type, final String desc) {
		this.type = type;
		this.desc = desc;
	}
}
