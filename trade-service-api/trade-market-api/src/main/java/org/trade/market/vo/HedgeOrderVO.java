package org.trade.market.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * A-Book 对冲下单请求 VO
 * trade-core → trade-market
 */
@Data
public class HedgeOrderVO {
	private Long legId;

	/**
	 * LP 行情源编码（对应 market_quote_source.code，例如 oz1）
	 */
	private String quoteSourceCode;

	/**
	 * trade-core 原始订单 ID（ExecutionReport 回调时用于对应）
	 */
	private Long orderId;

	/**
	 * 交易品种（例如 EURUSD）
	 */
	private String symbol;

	/**
	 * 交易方向 BUY / SELL
	 */
	private String buySell;

	/**
	 * 手数（lot size）
	 */
	private BigDecimal qty;

	/** 每手合约数量，OneZero 的 OrderQty 使用标的数量。 */
	private Integer contractSize;

	/**
	 * 成交价格（最优报价）
	 */
	private BigDecimal price;
}
