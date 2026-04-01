package org.trade.social.constants;

public enum LeadStatusEnum {

	AVAILABLE(1, "可跟单"),
	FULL(2, "已满员"),
	FOLLOWED(3, "已跟单");
	private final Integer value;

	private final String name;

	LeadStatusEnum(Integer value, String name) {
		this.value = value;
		this.name = name;
	}

	public Integer getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

}
