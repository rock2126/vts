package org.trade.market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 可用状态
 */
@Getter
@AllArgsConstructor
public enum UsableStatus {
	ENABLE("1", "启用"),
	DISABLED("0", "禁用");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
