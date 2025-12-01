package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum JumpEnum {

	GC(0, "产生佣金跳传"),
	CR(1, "返佣记录"),
	CL(2, "名下客户");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private JumpEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
