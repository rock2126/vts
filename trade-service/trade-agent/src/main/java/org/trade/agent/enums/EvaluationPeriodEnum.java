package org.trade.agent.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum EvaluationPeriodEnum {
	/**
	 *  		@ApiModelProperty(value = "统计周期（0-天；1-周；2-月；3-季度）")
	 */
	MONTHLY(0, "每月"),
	SEMIANNUALLY(1, "每半年"),
	QUARTERLY(2,"每季度"),
	CUMULATIVE(3,"累计");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private EvaluationPeriodEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
