package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum StatisticPeriodEnum {
	/**
	 *  		@ApiModelProperty(value = "统计周期（0-天；1-周；2-月；3-季度）")
	 */
	DAY(0, "天"),
	WEEK(1, "周"),
	MONTH(2,"月"),
	QUARTER(3,"季度"),
	REAL_TIME(4,"实时");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private StatisticPeriodEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
