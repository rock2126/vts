package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易许可
 */
@Getter
@AllArgsConstructor
public enum TradeLicense {
	ENABLE("10", "完全访问"),
	DISABLED("20", "禁用"),
	ONLY_BUY("30", "仅买入"),
	ONLY_SELL("40", "仅卖出"),
	ONLY_CLOSE("50", "仅平仓");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;

}
