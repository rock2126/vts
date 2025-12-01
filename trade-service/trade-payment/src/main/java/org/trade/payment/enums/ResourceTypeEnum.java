package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ResourceTypeEnum {

	WECHAT("wechat", "微信"),
	BANK("bank", "银行"),
	ALIPAY("alipay", "阿里支付");

	@EnumValue
	private final String type;
	private final String name;

	public String getType() {
		return this.type;
	}

	public String getName() {
		return this.name;
	}

	private ResourceTypeEnum(final String type, final String name) {
		this.type = type;
		this.name = name;
	}
}
