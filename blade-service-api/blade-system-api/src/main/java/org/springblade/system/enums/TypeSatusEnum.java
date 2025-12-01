package org.springblade.system.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum TypeSatusEnum {

	APP(1, "查APP版本是否有更新"),
	AB(2, "查AB面");

	@EnumValue
	private final Integer status;
	private final String name;


	private TypeSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}

	// 根据名称查找状态值
	public static TypeSatusEnum getStatusByStatus(Integer status) {
		for (TypeSatusEnum statusEnum : values()) {
			if (statusEnum.getStatus().equals(status)) {
				return statusEnum;
			}
		}
		return null;
	}
}
