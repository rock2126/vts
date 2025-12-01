package org.trade.mt5.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 由持仓相关的交易执行的操作类型以 IMTDeal::EnDealEntry 枚举。
 */
@Getter
@AllArgsConstructor
public enum EnDealEntry {
	ENTRY_IN(0), //输入市场或者添加量。
	ENTRY_OUT(1), //从市场或部分平仓退出。
	ENTRY_INOUT(2), //关闭现有持仓并反向开设新持仓的交易。 这仅适用于单边持仓账户系统（EnMarginMode::MARGIN_MODE_RETAIL 或者 EnMarginMode::MARGIN_MODE_EXCHANGE_DISCOUNT)。例如，如果有一个Buy 1.0 EURUSD持仓，则执行一个Sell 3.0 EURUSD反向交易。在这种情况下，交易者最终将持有一个Sell 2.0 EURUSD持仓，这与之前存在的持仓相反。在这种情况下，持仓单不会改变。
	ENTRY_OUT_BY(3); //平仓依据 ― 健全交易品种的两个对应持仓同时平仓。该操作类型仅用于锁仓模式 (EnMarginMode::MARGIN_MODE_RETAIL_HEDGED）。

	/** 编码 */
	@EnumValue
	private final Integer code;

	/** 根据值获取枚举项 */
	public static EnDealEntry fromValue(int code) {
		for (EnDealEntry enDealEntry : EnDealEntry.values()) {
			if (enDealEntry.getCode() == code) {
				return enDealEntry;
			}
		}
		System.err.println("No constant with value " + code);
		return null;
	}
}
