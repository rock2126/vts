package org.trade.market.primexm.market;

import org.springblade.common.dto.DepthDataDTO;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单薄
 */
public class MarketBookInfo {

	// Ticker
//	public static ConcurrentHashMap<String, SymbolNewTickerVO> symbolTickerMap = new ConcurrentHashMap<>();
	// 存储订单薄数据
	public static ConcurrentHashMap<String, String> symbolMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, List<DepthDataDTO>> marketMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, String> marketMapOld = new ConcurrentHashMap<>();
	// 每分钟高开低收
	public static ConcurrentHashMap<String, LinkedList<BigDecimal>> holcMap = new ConcurrentHashMap<>();

	/** 初始化订单薄 TODO 线程安全 */
	public static void initMarketBook(String mdReqID, List<DepthDataDTO> bids, List<DepthDataDTO> asks) {
		// 初始化 Bids
		marketMap.put(mdReqID + "-0", bids);
		// 初始化 Asks
		marketMap.put(mdReqID + "-1", asks);
	}

	/** 更新订单薄 TODO 线程安全 */
	public static void updateMarketBook(String symbolKey, Integer quoteKey, BigDecimal price, BigDecimal amount) {
		// 更新 marketMap
		marketMap.compute(symbolKey, (key, innerArray) -> {
			if (innerArray == null) { return null; } // 如果不存在，则不更新，返回null即可
			DepthDataDTO innerJson = innerArray.get(quoteKey);
			if (innerJson == null) innerJson = new DepthDataDTO();
			if (price != null) innerJson.setPrice(price);
			if (amount != null) innerJson.setAmount(amount);
			innerArray.set(quoteKey, innerJson);
			return innerArray; // 返回更新后的内层Map
		});
	}

	/** 移除订单薄 TODO 线程安全 */
	public static void removeMarketBook(String symbolKey, Integer quoteKey) {
		// 1、移除 bagOrderMap
		marketMap.computeIfPresent(symbolKey, (key, innerArray) -> {
			if (innerArray == null) { return null; } // 如果不存在，则不更新，返回null即可
			DepthDataDTO innerJson = innerArray.get(quoteKey);
			if (innerJson != null) {
				innerJson.setPrice(BigDecimal.ZERO);
				innerJson.setAmount(BigDecimal.ZERO);
				innerArray.set(quoteKey, innerJson);
			}
			return innerArray; // 返回更新后的内层Map
		});
	}

	/** 更新高开低收 以卖价第一口 TODO 线程安全 */
	public static void updateHolcMap(String symbol, BigDecimal price, long timestamp) {
		// 获取当前分钟的起始时间（时间戳）
//		long timestamp = dateTime.truncatedTo(ChronoUnit.MINUTES).toEpochSecond(ZoneOffset.of("+08:00"));
		if (price.compareTo(BigDecimal.ZERO) > 0)
			holcMap.compute(symbol + "-" + timestamp, (key, innerSet) -> {
				if (innerSet == null) {
					innerSet = new LinkedList<BigDecimal>();
					// 第一次创建获取上一分钟的最后时间
					LinkedList<BigDecimal> lastHolc = holcMap.get(symbol + "-" + (timestamp - 60));
					if (lastHolc != null && lastHolc.size() > 0 && lastHolc.getLast().compareTo(BigDecimal.ZERO) > 0) innerSet.add(lastHolc.getLast());
				}
				innerSet.add(price);
				return innerSet; // 返回更新后的内层Map
			});
	}
}
