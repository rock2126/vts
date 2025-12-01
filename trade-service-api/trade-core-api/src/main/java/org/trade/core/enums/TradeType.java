package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 成交类型
 */
@Getter
@AllArgsConstructor
public enum TradeType {
	IN("10", "IN"),
	OUT("20", "OUT"),
	IN_OUT("30", "IN/OUT");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
