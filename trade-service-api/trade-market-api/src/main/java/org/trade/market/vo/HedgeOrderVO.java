package org.trade.market.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * A-Book 对冲下单请求 VO
 * trade-core → trade-market
 */
@Data
public class HedgeOrderVO {

	/**
	 * LP 数据源编码（对应 market_datasource.code，例如 oz1）
	 */
	private String datasource;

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

	/**
	 * 成交价格（最优报价）
	 */
	private BigDecimal price;
}
