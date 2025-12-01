package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 可用预付款
 */
@Getter
@AllArgsConstructor
public enum UsableAdvanceCharge {
	NOT_PROFIT_LOSS("10", "不计算未实现的盈利/亏损"),
	PROFIT_LOSS("20", "计算未实现的盈利/亏损");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
