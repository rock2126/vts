package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum TradeDirectionEnum {
	/**
	 *
	 */
	SELL(2, "卖出"),
	BUY(1, "买入");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private TradeDirectionEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
