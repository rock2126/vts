package org.trade.market.onezero.market;

import org.springblade.common.dto.DepthDataDTO;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OneZero 订单薄
 *
 * OZ 使用标准 FIX 行情消息：
 *   全量刷新：MarketDataSnapshotFullRefresh (35=W)，条目 ID = QuoteEntryID <299>（String）
 *   增量刷新：MarketDataIncrementalRefresh (35=X)，条目 ID = MDEntryID <278>（String）
 *
 * 订单薄以 Symbol 为 Key，内层以 String EntryID 为 Key，区别于 PrimeXM 的整数索引。
 */
public class MarketBookInfo {

	/**
	 * bidBookMap: Symbol -> { MDEntryID -> DepthDataDTO }
	 * OZ 对每个交易品种维护一个以 EntryID 为键的 Bid 报价表
	 */
	public static ConcurrentHashMap<String, ConcurrentHashMap<String, DepthDataDTO>> bidBookMap = new ConcurrentHashMap<>();

	/**
	 * askBookMap: Symbol -> { MDEntryID -> DepthDataDTO }
	 * OZ 对每个交易品种维护一个以 EntryID 为键的 Ask 报价表
	 */
	public static ConcurrentHashMap<String, ConcurrentHashMap<String, DepthDataDTO>> askBookMap = new ConcurrentHashMap<>();

	/** 最新订单薄 JSON 快照（用于对比是否有变化） */
	public static ConcurrentHashMap<String, String> marketMapOld = new ConcurrentHashMap<>();

	/** 每分钟高开低收 */
	public static ConcurrentHashMap<String, LinkedList<BigDecimal>> holcMap = new ConcurrentHashMap<>();

	/** 清空所有状态 */
	public static void clearAll() {
		bidBookMap.clear();
		askBookMap.clear();
		marketMapOld.clear();
		holcMap.clear();
	}

	/** 是否已有至少一个品种的订单薄 */
	public static boolean isInitialized() {
		return !bidBookMap.isEmpty();
	}
}
