package org.trade.crm.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 银行卡类型
 */
@Getter
@AllArgsConstructor
public enum BankCardType {
	DEBIT_CARD("10", "借记卡"),
	CREDIT_CARD("20", "信用卡");

	/** 编码 */
	@EnumValue
	private final String code;

	/** 名称 */
	private final String name;
}
