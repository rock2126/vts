package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum UserReportEnum {

	PASS(1, "通过"),
	FAIL(2, "失败");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private UserReportEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
