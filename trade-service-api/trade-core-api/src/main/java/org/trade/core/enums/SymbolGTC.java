package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 品种交易到期
 */
@Getter
@AllArgsConstructor
public enum SymbolGTC {
	DAY_VALID("10", "当日有效，包括SL/TP"),
	DAY_VALID_NOT("20", "当日前有效，不包括SL/TP"),
	CLIENT_CANCEL("30", "直到客户取消");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
