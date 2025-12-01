package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum FundsTypeTypeEnum {

	DEPOSIT(1, "入金"),
	WITHDRAWAL(2, "出金");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private FundsTypeTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
