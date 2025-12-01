package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum CertificateSatusEnum {
	/**
	 *  `status` int(2) DEFAULT '1' COMMENT '订单状态（1待支付 2支付成功3支付失败）',
	 */
	SUBMIT(1, "已提交"),
	NOSUBMIT(0, "未提交"),
	PASS(2, "审核通过"),
	FAIL(3, "审核失败");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private CertificateSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
