package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 保证金类型
 */
@Getter
@AllArgsConstructor
public enum MarginType {
	CROSS_MARGIN("10", "全仓"),
	ISOLATED_MARGIN("20", "逐仓");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
