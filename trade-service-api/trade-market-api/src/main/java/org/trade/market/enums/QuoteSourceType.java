package org.trade.market.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 行情源
 */
@Getter
@AllArgsConstructor
public enum QuoteSourceType {
	PRIMEXM("primexm", "PrimeXM"),
	MT5("mt5", "MT5"),
	BINANCE("binance", "币安"),
	ONEZERO("onezero", "OneZero");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
