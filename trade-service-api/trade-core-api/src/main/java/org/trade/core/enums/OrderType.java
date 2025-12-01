package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单类型
 */
@Getter
@AllArgsConstructor
public enum OrderType {
	MARKET_ORDER("10", "市价单"),
	STOP_LOSS_ORDER("20", "止损单"),
	TAKE_PROFIT_ORDER("30", "止盈单"),
	LIMIT_BUY_ORDER("40", "限价买入单"),
	LIMIT_SELL_ORDER("50", "限价卖出单"),
	STOP_LOSS_LIMIT_BUY_ORDER("60", "止损限价买入单"),
	STOP_LOSS_LIMIT_SELL_ORDER("70", "止损限价卖出单"),
	STOP_LOSS_MARKET_BUY_ORDER("80", "止损市价买入单"),
	STOP_LOSS_MARKET_SELL_ORDER("90", "止损市价卖出单");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

	/**
	 * 根据code获取枚举
	 * @return
	 */
	public static OrderType getByCode(String code) {
		for (OrderType ot : OrderType.values()) {
			if (ot.getCode().equals(code)) {
				return ot;
			}
		}
		return null;
	}

		public static String getNameByCode(String code) {
			for (OrderType ot : OrderType.values()) {
				if (ot.getCode().equals(code)) {
					return ot.getName();
				}
			}
			return null;
		}

	}
