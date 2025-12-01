package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 持仓订单状态
 */
@Getter
@AllArgsConstructor
public enum BagOrderStatus {
	BAG("10", "持仓中"),
	FINISH("20", "已完成");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
