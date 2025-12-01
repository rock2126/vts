package org.trade.follow.constants;

public enum FollowerTypeEnum implements BaseEnum<String> {
	FIXED_AMOUNT("10", "固定金额"),
	FIXED_RATIO("20", "固定比例");

	private final String value;
	private final String name;

	private FollowerTypeEnum(String value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public String getValue() {
		return this.value;
	}

	public String getName() {
		return this.name;
	}


}
