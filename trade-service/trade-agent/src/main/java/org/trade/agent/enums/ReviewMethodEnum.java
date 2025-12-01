package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ReviewMethodEnum {
	/**
	 *  `status` 审核方式（1人工审核，2自动审核）
	 */
	MANUAL(1, "人工审核"),
	AUTO(2, "自动审核");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ReviewMethodEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
