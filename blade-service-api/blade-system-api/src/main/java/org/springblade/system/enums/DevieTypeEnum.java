package org.springblade.system.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum DevieTypeEnum {

	ios("ios", "ios"),
	android("android", "android");

	@EnumValue
	private final String type;
	private final String name;


	private DevieTypeEnum(final String type, final String name) {
		this.type = type;
		this.name = name;
	}

	public static DevieTypeEnum getStatusByStatus(String type) {
		for (DevieTypeEnum statusEnum : values()) {
			if (statusEnum.getType().equals(type)) {
				return statusEnum;
			}
		}
		return null;
	}
}
