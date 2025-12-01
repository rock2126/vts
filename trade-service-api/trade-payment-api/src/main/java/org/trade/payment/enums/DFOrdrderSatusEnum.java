package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum DFOrdrderSatusEnum {
	/**
	 *  （1待回调 2已到账）
	 */
	WAIT_CALLBACK(1, "待回调"),
	RECEIPT(2, "已到账");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private DFOrdrderSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
