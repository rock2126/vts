package org.trade.payment.enums.callback;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum PaymentMessageType {
	CREGIS_RECHARGE("recharge", "充值回调"),

	CREGIS_WITHDRAWAL("withdrawal", "提币回调");


	private final String code;


	private final String name;
}
