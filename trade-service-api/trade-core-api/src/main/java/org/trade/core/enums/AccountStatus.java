package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易账号状态
 */
@Getter
@AllArgsConstructor
public enum AccountStatus {
	DISABLED("0", "禁用"),
	ENABLE("1", "启用"),
	FOLLOW("2", "跟单");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
