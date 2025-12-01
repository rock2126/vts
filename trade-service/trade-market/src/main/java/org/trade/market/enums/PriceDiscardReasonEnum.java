package org.trade.market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 价格丢弃原因
 */
@Getter
@AllArgsConstructor
public enum PriceDiscardReasonEnum {
	NORMAL("00", "正常"),
	DISCARD("10", "丢弃过滤"),
	SPREAD_MIN("20", "点差最小"),
	SPREAD_MAX("30", "点差最大"),
	ORDINARY("40", "普通过滤");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
