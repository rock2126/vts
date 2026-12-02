package org.trade.market.vo;

import java.math.BigDecimal;

/** Classification shared by the two FIX 4.4 execution-report handlers. */
public enum HedgeExecution {
	FILLED(2, true), REJECTED(3, true), PARTIAL(4, false), PARTIAL_CLOSED(8, true), CANCELED(6, true);

	public final int code;
	public final boolean terminal;

	HedgeExecution(int code, boolean terminal) {
		this.code = code;
		this.terminal = terminal;
	}

	public static HedgeExecution fromFix(char execType, char ordStatus, BigDecimal cumQty) {
		switch (execType) {
			case 'F': return ordStatus == '2' ? FILLED : ordStatus == '1' ? PARTIAL : null;
			case '2': return FILLED;
			case '1': return PARTIAL;
			case '8': return REJECTED;
			case '4':
			case 'C': return cumQty != null && cumQty.signum() > 0 ? PARTIAL_CLOSED : CANCELED;
			default: return null;
		}
	}
}
