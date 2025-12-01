package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum CollectionTypeEnum {

	/**
     * 		@ApiModelProperty(value = "渠道交易类型（1表示储值模式，2表示订单模式）")
	 */
	SAVE_MODE(1, "储值模式"),
	ORDER_MODE(2, "订单模式");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private CollectionTypeEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
