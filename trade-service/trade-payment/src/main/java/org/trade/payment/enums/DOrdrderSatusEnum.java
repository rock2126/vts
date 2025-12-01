package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum DOrdrderSatusEnum {
	/**
	 *  `status` int(2) DEFAULT '1' COMMENT '订单状态（1待支付 2支付成功3支付失败）',
	 */
	WAIT(1, "待支付"),
	SUCCESS(2, "支付成功,OTC为已到账"),
	FAIL(3, "支付失败");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private DOrdrderSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
