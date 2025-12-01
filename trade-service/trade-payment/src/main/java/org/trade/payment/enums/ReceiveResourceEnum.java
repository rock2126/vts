package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ReceiveResourceEnum {

	HAVE(1, "占用"),
	RELEASE(2, "释放");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ReceiveResourceEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
