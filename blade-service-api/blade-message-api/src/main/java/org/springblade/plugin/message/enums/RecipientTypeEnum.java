package org.springblade.plugin.message.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.Getter;

@Getter
public enum RecipientTypeEnum {

	ALL_USERS(1, "全部用户"),
	CLIENT_GROUP(2, "客户组"),
	CUSTOMER(3, "客户"),
	ACCOUNT_TYPE(4, "账户类型");

	@EnumValue
	private final int code;
	private final String description;

	RecipientTypeEnum(int code, String description) {
		this.code = code;
		this.description = description;
	}
}
