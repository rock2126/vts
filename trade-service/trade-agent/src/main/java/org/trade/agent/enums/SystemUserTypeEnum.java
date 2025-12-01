package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;

public enum SystemUserTypeEnum {

	AGENT(4, "代理商注册"),
	USER(5, "代理商邀请普通用户注册");

	@EnumValue
	private final Integer type;
	private final String desc;
	@JsonValue
	public Integer getType() {
		return this.type;
	}

	public String getDesc() {
		return this.desc;
	}

	private SystemUserTypeEnum(final Integer type, final String desc) {
		this.type = type;
		this.desc = desc;
	}
}
