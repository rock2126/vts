package org.trade.market.service;

import java.math.BigDecimal;

/**
 * LP 执行回报监听接口（通用，支持所有 LP 数据源）
 *
 * <p>实现类：{@code trade-market} 模块的 {@code LpResultListenerImpl}
 * <p>调用方：各 ds-*-jar 模块（onezero、primexm 等）通过 {@code SpringUtil.getBean} 调用
 *
 * <h3>hedgeStatus 取值</h3>
 * <ul>
 *   <li>2 — 成交（ExecType=F, OrdStatus=2）</li>
 *   <li>3 — 拒绝 / IOC 超时撤销（ExecType=8 / ExecType=4）</li>
 *   <li>4 — 部分成交（ExecType=F, OrdStatus=1）</li>
 *   <li>5 — 撤单被拒，订单仍活跃（OrderCancelReject 35=9）</li>
 * </ul>
 */
public interface ILpResultListener {

	/**
	 * LP 执行回报回调
	 *
	 * @param tradeOrderId  trade-core 订单 ID
	 * @param lpOrderId     LP 分配的订单 ID（FIX Tag 37，撤单被拒时为 null）
	 * @param clOrdId       我方 ClOrdID（FIX Tag 11）
	 * @param execPrice     成交价格（FIX Tag 31，未成交时为 null）
	 * @param hedgeStatus   对冲状态（见类注释）
	 * @param rejectReason  拒绝/撤单被拒原因文本（FIX Tag 58 / CxlRejReason）
	 * @param rawMessage    LP 原始 FIX 消息字符串（用于审计）
	 * @param datasource    数据源编码，如 "onezero5"
	 */
	void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
	                       BigDecimal execPrice, int hedgeStatus, String rejectReason,
	                       String rawMessage, String datasource);
}
