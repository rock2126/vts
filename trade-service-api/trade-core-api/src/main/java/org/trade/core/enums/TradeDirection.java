package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易方向
 */
@Getter
@AllArgsConstructor
public enum TradeDirection {
	BUY("10", "买"),
	SELL("20", "卖"),
	BUY_OR_SELL("30", "买卖");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
