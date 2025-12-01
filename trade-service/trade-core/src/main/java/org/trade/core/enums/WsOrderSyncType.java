package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * websocket 订单同步类型
 */
@Getter
@AllArgsConstructor
public enum WsOrderSyncType {
	LIMIT_ORDER("10", "限价单变更"),
	MARKET_ORDER("20", "持仓单变更"),
	ACCOUNT("30", "账户变更"),
	TRADING("40", "成交记录");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
