package org.trade.follow.constants;

public enum ProfitSharingRecordStatusEnum {

	SUCCESS(1, "成功"),
	FAIL(2, "失败");
	private final Integer value;

	private final String name;

	ProfitSharingRecordStatusEnum(Integer value, String name) {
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
