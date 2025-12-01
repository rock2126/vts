package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum UserReportEnum {

	/**
	 * (1留存率，2平均总入金，3平均总出金，4平均净入金，5平均总手数)
	 */
	retention(1, "留存率"),

	deposit(2, "平均总入金"),
	withdraw(3, "平均总出金"),
	netdeposit(4, "平均净入金"),
	lot(5, "平均总手数");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private UserReportEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
