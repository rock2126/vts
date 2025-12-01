package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ReceiveEnum {


	IDLE(0, "空闲"),
	OCCUPY(1, "占用"),
	DISABLE(2, "禁用"),
	AUTOSTOP(3, "自动停用");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ReceiveEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
