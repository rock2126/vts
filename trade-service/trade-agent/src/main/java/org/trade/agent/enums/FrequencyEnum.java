package org.trade.agent.enums;

import java.util.concurrent.TimeUnit;

public enum FrequencyEnum {
	DAILY(1, TimeUnit.DAYS),
	WEEKLY(7, TimeUnit.DAYS),
	MONTHLY(30, TimeUnit.DAYS);

	private final long duration;
	private final TimeUnit timeUnit;

	FrequencyEnum(long duration, TimeUnit timeUnit) {
		this.duration = duration;
		this.timeUnit = timeUnit;
	}

	public long getDuration() {
		return duration;
	}

	public TimeUnit getTimeUnit() {
		return timeUnit;
	}
}
