package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ClientStatusEnum {

	PASS(20, "已认证"),
	WAIT(10, "待审核");

	@EnumValue
	private final Integer status;
	private final String description;

	public Integer getStatus() {
		return this.status;
	}

	public String getDescription() {
		return this.description;
	}

	private ClientStatusEnum(final Integer status, final String description) {
		this.status = status;
		this.description = description;
	}
}
