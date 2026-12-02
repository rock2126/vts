package org.trade.core.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * LP 执行回报回调 DTO
 * trade-market → trade-core
 */
@Data
public class LpCallbackDTO {
	private BigDecimal cumulativeQty;
	private boolean baseUnits;

	/**
	 * trade-core 原始订单 ID
	 */
	private Long orderId;

	/**
	 * LP 分配的订单 ID（ExecutionReport Tag 37）
	 */
	private String lpOrderId;

	/**
	 * 我方 ClOrdID（Tag 11）
	 */
	private String clOrdId;

	/**
	 * LP 成交价格（Tag 31）
	 */
	private BigDecimal execPrice;

	/**
	 * LP 执行状态: 2=成交 3=拒绝/超时 4=部分成交 5=撤单被拒(订单仍活跃)
	 */
	private Integer lpStatus;

	/**
	 * 拒绝原因（Tag 58）
	 */
	private String rejectReason;

	/**
	 * LP 原始回报 JSON
	 */
	private String rawResponse;

	/**
	 * 行情源编码 (quoteSource code，用于填写 lp_name)
	 */
	private String quoteSourceCode;
}
