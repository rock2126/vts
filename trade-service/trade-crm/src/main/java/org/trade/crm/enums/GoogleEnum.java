package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum GoogleEnum {

	GOOGLE_STATUS_NO(0, "未绑定"),
	GOOGLE_STATUS_YES(1, "已绑定");

	@EnumValue
	private final Integer status;
	private final String description;

	public Integer getStatus() {
		return this.status;
	}

	public String getDescription() {
		return this.description;
	}

	private GoogleEnum(final Integer status, final String description) {
		this.status = status;
		this.description = description;
	}
}
