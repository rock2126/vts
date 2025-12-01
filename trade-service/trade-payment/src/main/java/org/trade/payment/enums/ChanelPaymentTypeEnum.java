package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ChanelPaymentTypeEnum {

	OTC(1, "OTC支付"),
	CHAIN(2, "链支付");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ChanelPaymentTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
