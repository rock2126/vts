package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WithdrawAuditModeEnum {
	/**
	 *  	@ApiModelProperty(value = "提现审核模式 (0: 自动审核, 1: 手动审核)")
	 */
	AUTOAUDIT(0, "自动审核"),
	MANUALAUDIT(1, "手工审核");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WithdrawAuditModeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
