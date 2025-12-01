package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 品种分类
 */
@Getter
@AllArgsConstructor
public enum SymbolCalculationType {
	FOREIGN_CURRENCY("10", "外汇"),
	CFD("20", "差价合约 (CFD) 杠杆");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
