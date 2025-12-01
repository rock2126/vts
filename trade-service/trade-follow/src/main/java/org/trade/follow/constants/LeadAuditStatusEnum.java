package org.trade.follow.constants;

public enum LeadAuditStatusEnum implements BaseEnum<Integer> {

	PENDING(0, "待审核"),
	APPROVED(1, "已审核"),
	REJECTED(2, "已拒绝");
	private final Integer value;

	private final String name;

	LeadAuditStatusEnum(Integer value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public Integer getValue() {
		return value;
	}

	public String getName() {
		return name;
	}

}
