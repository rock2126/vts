package org.trade.social.constants;

public enum FlagEnum implements BaseEnum<Integer> {
	TRUE(1, "是"),
	FALSE(0, "否");

	private final Integer value;
	private final String name;

	private FlagEnum(Integer value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public Integer getValue() {
		return this.value;
	}

	public String getName() {
		return this.name;
	}

	public static boolean isTrue(Integer flag) {
		return TRUE.getValue().equals(flag);
	}

	public static boolean isFalse(Integer flag) {
		return FALSE.getValue().equals(flag);
	}

	public static Integer of(Boolean value) {
		if (value == null) {
			return FALSE.getValue();
		} else {
			return value ? TRUE.getValue() : FALSE.getValue();
		}
	}
}
