package org.trade.market.vo;

import lombok.Data;

/**
 * A-Book 撤单请求 VO
 * trade-core → trade-market
 */
@Data
public class HedgeCancelVO {

	/**
	 * LP 行情源编码（对应 market_quote_source.code，例如 oz1）
	 */
	private String quoteSourceCode;

	/**
	 * trade-core 原始订单 ID
	 */
	private Long orderId;

	/**
	 * 我方 ClOrdID（Tag 11）- 可选，若为 null 则按 orderId 反查
	 */
	private String clOrdId;
}
