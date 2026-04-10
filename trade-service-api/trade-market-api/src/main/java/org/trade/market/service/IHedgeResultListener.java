package org.trade.market.service;

import java.math.BigDecimal;

/**
 * LP 执行回报监听接口
 * 由 trade-market 实现，ds-onezero-jar 通过 SpringUtil 调用
 */
public interface IHedgeResultListener {

	/**
	 * 当收到 LP ExecutionReport 时回调
	 *
	 * @param tradeOrderId  trade-core 订单 ID
	 * @param lpOrderId     LP 分配的订单 ID（Tag 37）
	 * @param clOrdId       我方 ClOrdID（Tag 11）
	 * @param execPrice     LP 成交价格（Tag 31，拒绝时为 null）
	 * @param hedgeStatus   对冲状态 2=成交 3=拒绝 4=部分成交
	 * @param rejectReason  拒绝原因（Tag 58）
	 * @param rawMessage    原始 FIX 消息字符串
	 * @param datasource    行情源编码（用于填写 lp_name）
	 */
	void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
	                       BigDecimal execPrice, int hedgeStatus, String rejectReason, String rawMessage,
	                       String datasource);
}
