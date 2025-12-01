package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单模式
 */
@Getter
@AllArgsConstructor
public enum OrderMode {
	NETTING("10", "净额"),
	LOCKED_POSITION("20", "锁仓");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
