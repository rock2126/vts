package org.springblade.system.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum AppUpdateSatusEnum {
	/**
	 * 更新状态（1强制更新、2更新提示、3不提示更新）
	 */
	mandatory_update(1, "强制更新"),
	update_prompt(2, "更新提示"),
	no_update_prompt(3,"不提示更新");

	@EnumValue
	private final Integer status;
	private final String name;


	private AppUpdateSatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}

	// 根据名称查找状态值
	public static AppUpdateSatusEnum getStatusByStatus(Integer status) {
		for (AppUpdateSatusEnum statusEnum : values()) {
			if (statusEnum.getStatus().equals(status)) {
				return statusEnum;
			}
		}
		return null;
	}
}
