package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum SourceEnum {

	MANAGER(0, "运营后台"),
	AGENT(1, "代理商");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private SourceEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
