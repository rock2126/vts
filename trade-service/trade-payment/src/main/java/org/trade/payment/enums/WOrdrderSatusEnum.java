package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WOrdrderSatusEnum {

	WAIT(0, "待审核"),
	RECEIPT(3, "已到账"),
	FAIL(4, "失败"),
	WITHDRAW(5, "提现中");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WOrdrderSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
