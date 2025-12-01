package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RecordsType {

	DEPOSIT("10", "充值"),
	DEPOSIT_SIMULATE("11", "充值(模拟)"),
	WITHDRAWAL("20", "提现"),
	MARGIN("30", "保证金"),
	PROFIT("40", "盈亏"),
	HANDLING_FEES("41", "手续费"),
	INTEREST_FEES("42", "库存费"),
	GIFT("50", "赠金"),
	TRANSFER("60", "划转"),
	BACK("80", "提现退回"),
	FOLLOW_PROFIT("70", "跟单分润"),
	ZERO("999", "归零"),
	BALANCE("1000", "结余");

	@EnumValue
	private final String type;

	private final String name;

}
