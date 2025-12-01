package org.trade.payment.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

public enum ChannelStatusEnum {

	/**
	 * 	@ApiModelProperty(value = "开关状态，1打开，0关闭")
	 */
	OPEN(1, "打开"),
	CLOSE(0, "关闭");

	@EnumValue
	private final Integer status;
	private final String name;

	public Integer getStatus() {
		return this.status;
	}

	public String getName() {
		return this.name;
	}

	private ChannelStatusEnum(final Integer status, final String name) {
		this.status = status;
		this.name = name;
	}
}
