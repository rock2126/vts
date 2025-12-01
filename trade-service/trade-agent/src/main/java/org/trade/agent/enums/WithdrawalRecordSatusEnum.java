package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum WithdrawalRecordSatusEnum {
	/**
	 *  `status` 成功，拒绝，待处理
	 */
	WAIT(0, "待处理"),
	SUCCESS(1, "成功/完成"),
	FAIL(2, "拒绝");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private WithdrawalRecordSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
