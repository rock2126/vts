package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum StrategyEnum {

	FEEPERCENT("feePercentStrategy", "固定金额"),
	FIXEDAMOUNT("fixedAmountStrategy", "手续费百分比"),
	PROFITLOSS("profitLossPercentageStrategy", "盈亏百分比"),
	NETDEPOSIT("netDepositStrategy", "净入金百分比");


	@EnumValue
	private final String beanName;
	private final String desc;

	public String getBeanName() {
		return this.beanName;
	}

	public String getDesc() {
		return this.desc;
	}

	private StrategyEnum(final String baenName, final String desc) {
		this.desc = desc;
		this.beanName = baenName;
	}
}
