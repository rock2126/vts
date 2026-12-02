package org.trade.core.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

/** Measures the time seen by the caller, including waits before and after JDBC execution. */
@Slf4j
public final class SlowTradeStep implements AutoCloseable {
	private static final long SLOW_MILLIS = 100;

	private final String step;
	private final String symbol;
	private final long startNanos = System.nanoTime();

	public SlowTradeStep(String step, String symbol) {
		this.step = step;
		this.symbol = symbol;
	}

	@Override
	public void close() {
		long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
		if (elapsedMs >= SLOW_MILLIS) {
			log.warn("Slow trade step={} symbol={} elapsedMs={}", step, symbol, elapsedMs);
		}
	}
}
