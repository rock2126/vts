package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TransactionTypeEnum {

	IN(1, "转入"),
	OUT(2, "提现");

	@EnumValue
	private final Integer type;
	private final String desc;

	public Integer getType() {
		return this.type;
	}

	public String getDesc() {
		return this.desc;
	}

	private TransactionTypeEnum(final Integer type, final String desc) {
		this.type = type;
		this.desc = desc;
	}
}
