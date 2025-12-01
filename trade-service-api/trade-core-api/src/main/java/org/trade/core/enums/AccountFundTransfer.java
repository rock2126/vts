package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 保证金类型
 */
@Getter
@AllArgsConstructor
public enum AccountFundTransfer {
	ALLOWABLE("10", "允许"),
	PROHIBIT("20", "禁止");

	/**
	 * 编码
	 */
	@EnumValue
	private final String code;

	/**
	 * 名称
	 */
	private final String name;

}
