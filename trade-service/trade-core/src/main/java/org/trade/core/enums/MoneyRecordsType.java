package org.trade.core.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资金变更类型
 */
@Getter
@AllArgsConstructor
public enum MoneyRecordsType {
	DEPOSIT("10", "充值"),
	ACTIVITY("90", "首充活动"),
	DEPOSIT_SIMULATE("11", "充值(模拟)"),
	WITHDRAWAL("20", "提现"),
	MARGIN("30", "保证金"),
	PROFIT("40", "盈亏"),
	HANDLING_FEES("41", "手续费"),
	INTEREST_FEES("42", "库存费"),
	GIFT("50", "赠金"),
	TRANSFER("60", "划转"),
	FOLLOW_PROFIT("70", "跟单分润"),
	BACK("80", "提现退回"),
	DIVIDEND("110", "公司行动分红"),
	AGENT_COMMISSION("120", "代理佣金转入"),
	ZERO("999", "归零"),
	BALANCE("1000", "结余");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
