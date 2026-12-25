package org.trade.market.primexm.market;

import org.springblade.common.dto.DepthDataDTO;

import java.math.BigDecimal;
import java.util.AbstractList;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReferenceArray;

/**
 * 订单薄
 */
public class MarketBookInfo {

	private static final long HOLC_RETENTION_SECONDS = 300L;

	// Ticker
//	public static ConcurrentHashMap<String, SymbolNewTickerVO> symbolTickerMap = new ConcurrentHashMap<>();
	// 存储订单薄数据
	public static ConcurrentHashMap<String, String> symbolMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, List<DepthDataDTO>> marketMap = new ConcurrentHashMap<>();
	public static ConcurrentHashMap<String, String> marketMapOld = new ConcurrentHashMap<>();
	// 每分钟高开低收
	public static ConcurrentHashMap<String, LinkedList<BigDecimal>> holcMap = new ConcurrentHashMap<>();

	/** 初始化订单薄 */
	public static void initMarketBook(String mdReqID, List<DepthDataDTO> bids, List<DepthDataDTO> asks) {
		// 初始化 Bids
		marketMap.put(mdReqID + "-0", new AtomicDepthList(bids));
		// 初始化 Asks
		marketMap.put(mdReqID + "-1", new AtomicDepthList(asks));
	}

	/** 更新订单薄 */
	public static void updateMarketBook(String symbolKey, Integer quoteKey, BigDecimal price, BigDecimal amount) {
		if (quoteKey == null || quoteKey < 0) {
			return;
		}
		// 更新 marketMap（写入新对象，避免并发读取看到半更新状态）
		marketMap.computeIfPresent(symbolKey, (key, innerArray) -> {
			if (quoteKey >= innerArray.size()) {
				return innerArray;
			}
			DepthDataDTO existing = innerArray.get(quoteKey);
			DepthDataDTO updated = new DepthDataDTO();
			updated.setPrice(price != null ? price : (existing != null ? existing.getPrice() : null));
			updated.setAmount(amount != null ? amount : (existing != null ? existing.getAmount() : null));
			innerArray.set(quoteKey, updated);
			return innerArray;
		});
	}

	/** 移除订单薄 */
	public static void removeMarketBook(String symbolKey, Integer quoteKey) {
		if (quoteKey == null || quoteKey < 0) {
			return;
		}
		marketMap.computeIfPresent(symbolKey, (key, innerArray) -> {
			if (quoteKey >= innerArray.size()) {
				return innerArray;
			}
			if (innerArray.get(quoteKey) != null) {
				DepthDataDTO cleared = new DepthDataDTO();
				cleared.setPrice(BigDecimal.ZERO);
				cleared.setAmount(BigDecimal.ZERO);
				innerArray.set(quoteKey, cleared);
			}
			return innerArray;
		});
	}

	/** 更新高开低收 以卖价第一口 */
	public static void updateHolcMap(String symbol, BigDecimal price, long timestamp) {
		if (symbol == null || price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
			return;
		}
		// 预先安全读取上一分钟末值，避免在 compute 桶锁内访问其他 key
		BigDecimal prevClose = null;
		LinkedList<BigDecimal> lastHolc = holcMap.get(symbol + "-" + (timestamp - 60));
		if (lastHolc != null) {
			synchronized (lastHolc) {
				if (!lastHolc.isEmpty() && lastHolc.getLast().compareTo(BigDecimal.ZERO) > 0) {
					prevClose = lastHolc.getLast();
				}
			}
		}
		final BigDecimal initialPrice = prevClose;
		holcMap.compute(symbol + "-" + timestamp, (key, innerSet) -> {
			if (innerSet == null) {
				innerSet = new LinkedList<>();
				if (initialPrice != null) {
					innerSet.add(initialPrice);
				}
			}
			synchronized (innerSet) {
				innerSet.add(price);
			}
			return innerSet;
		});
		// 清理超过保留窗口的历史分钟桶，防止内存持续增长
		holcMap.remove(symbol + "-" + (timestamp - HOLC_RETENTION_SECONDS));
	}

	/**
	 * 基于 AtomicReferenceArray 的定长无锁列表：
	 * 兼容 List<DepthDataDTO> 签名，支持高频单点更新与并发随机读，避免 CopyOnWriteArrayList 的数组拷贝开销。
	 */
	private static final class AtomicDepthList extends AbstractList<DepthDataDTO> implements RandomAccess {
		private final AtomicReferenceArray<DepthDataDTO> elements;

		private AtomicDepthList(List<DepthDataDTO> source) {
			int size = source == null ? 0 : source.size();
			this.elements = new AtomicReferenceArray<>(size);
			for (int i = 0; i < size; i++) {
				this.elements.set(i, source.get(i));
			}
		}

		@Override
		public DepthDataDTO get(int index) {
			return elements.get(index);
		}

		@Override
		public DepthDataDTO set(int index, DepthDataDTO element) {
			return elements.getAndSet(index, element);
		}

		@Override
		public int size() {
			return elements.length();
		}
	}
}
