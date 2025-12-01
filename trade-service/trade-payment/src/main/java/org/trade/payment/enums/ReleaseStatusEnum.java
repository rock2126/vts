package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ReleaseStatusEnum {

	OCCUPY(1, "占用，不可创建订单"),
	IDLE(2, "释放，可创建订单");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ReleaseStatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
