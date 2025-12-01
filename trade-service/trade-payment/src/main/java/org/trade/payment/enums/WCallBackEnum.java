package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WCallBackEnum {

	/**
	 * 	@ApiModelProperty("2签名驳回 4审批驳回 6交易成功 7交易失败")
	 */
	SIGN_BACK(2, "签名驳回"),
	SUCCESS(6, "支付成功"),
	FAIL(7, "支付失败");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WCallBackEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
