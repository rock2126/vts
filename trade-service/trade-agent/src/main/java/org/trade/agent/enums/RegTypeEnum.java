package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum RegTypeEnum {

	PHONE(1, "PHONE"),
	EMAIL(2, "EMAIL");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private RegTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}

	public static String getNameByStatus(Integer status) {
		for (RegTypeEnum regType : RegTypeEnum.values()) {
			if (regType.getStatus().equals(status)) {
				return regType.getName();
			}
		}
		return null;
	}

}
