package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单状态
 */
@Getter
@AllArgsConstructor
public enum OrderStatus {
	FINISH("10", "已完成"),
	ENTRUST("20", "委托中"),
	CANCEL("30", "已取消"),
	FAIL("40", "失败");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
