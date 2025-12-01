package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单创建原因
 */
@Getter
@AllArgsConstructor
public enum OrderCreateReason {
	CLIENT("10", "客户"),
	MANAGER("20", "经理"),
	DEALER("30", "经销商"),
	STOP_LOSS("40", "止损"),
	TAKE_PROFIT("50", "止盈"),
	STOP_OUT("60", "强制平仓"),
	FOLLOW_ORDER("70", "跟单订单"),
	FOLLOW_AUTO_POSITION("71","跟单自动平仓"),
	SYSTEM("1000", "系统");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
