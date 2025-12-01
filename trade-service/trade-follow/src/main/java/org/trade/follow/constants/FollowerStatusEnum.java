package org.trade.follow.constants;

public enum FollowerStatusEnum {

	IN_PROGRESS("10", "进行中"),
	COMPLETED("20", "已结束");
	private final String value;

	private final String name;

	FollowerStatusEnum(String value, String name) {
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
