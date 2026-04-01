package org.trade.social.constants;

public enum FollowerOrderStatusEnum {

	IN_PROGRESS("10", "进行中"),
	COMPLETED("20", "已完成"),
	FAIL("30", "跟单失败");
	private final String value;

	private final String name;

	FollowerOrderStatusEnum(String value, String name) {
		this.value = value;
		this.name = name;
	}

	public String getValue() {
		return value;
	}

	public String getName() {
		return name;
	}
}
