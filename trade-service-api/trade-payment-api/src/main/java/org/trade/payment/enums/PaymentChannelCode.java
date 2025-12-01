package org.trade.payment.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter
@AllArgsConstructor
public enum PaymentChannelCode {



	CREGIS("cregisCallbackLogPluginServiceImpl", "CREGIS支付通道");

	private final String code;
	private final String name;

	public PaymentChannelCode taoCode(String code) {
		for (PaymentChannelCode status : PaymentChannelCode.values()) {
			if (status.getCode().equals(code)) {
				return status;
			}
		}
		return null;
	}
}
