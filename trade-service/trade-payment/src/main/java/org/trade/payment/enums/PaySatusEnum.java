package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum PaySatusEnum {
	SUBMIT(1, "已提交"),
	NOSUBMIT(0, "未提交");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private PaySatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
