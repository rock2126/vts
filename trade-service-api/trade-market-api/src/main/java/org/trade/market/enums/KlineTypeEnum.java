package org.trade.market.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum KlineTypeEnum {

	MIN1("1min"),
	MIN5("5min"),
	MIN15("15min"),
	MIN30("30min"),
	MIN60("60min"),
	HOUR4("4hour"),
	DAY1("1day"),
	WEEK1("1week"),
	MON1("1mon");

	private final String code;

}
