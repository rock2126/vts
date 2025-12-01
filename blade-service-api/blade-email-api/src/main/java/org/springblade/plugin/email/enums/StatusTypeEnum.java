package org.springblade.plugin.email.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public enum StatusTypeEnum {

	ENABLE(2, "启用"),
	DISABLE(1, "禁用");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private StatusTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
