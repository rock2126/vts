package org.trade.listener.param;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MarginListenerParams {
	private String orderType;
	private Long accountId;
	private Long clientId;
	private Long orderId;
	private Long tradeAccountId;
	private BigDecimal tradeVolume;
	private BigDecimal price;
}
