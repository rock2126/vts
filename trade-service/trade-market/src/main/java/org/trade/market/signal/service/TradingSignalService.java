package org.trade.market.signal.service;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.trade.market.signal.config.TradingSignalProperties;
import org.trade.market.signal.dto.TradingSignalQuery;
import org.trade.market.signal.provider.MockTradingSignalProvider;
import org.trade.market.signal.provider.TradingSignalProvider;
import org.trade.market.signal.vo.TradingSignalListResponseVO;
import org.trade.market.signal.vo.TradingSignalVO;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Trading signals orchestration service using the Provider Adapter pattern.
 */
@Slf4j
@Service
public class TradingSignalService {

	private static final String REDIS_PREFIX = "market:trading-signals:";

	private final TradingSignalProperties properties;
	private final Map<String, TradingSignalProvider> providerMap;
	private final BladeRedis bladeRedis;
	private final ConcurrentHashMap<String, LocalCacheEntry> localCache = new ConcurrentHashMap<>();

	private record LocalCacheEntry(String payload, long expireAtMs) {}

	public TradingSignalService(
		TradingSignalProperties properties,
		List<TradingSignalProvider> providers,
		@Autowired(required = false) BladeRedis bladeRedis
	) {
		this.properties = properties;
		this.providerMap = providers.stream()
			.collect(Collectors.toMap(
				p -> p.getCode().toLowerCase(Locale.ROOT),
				Function.identity(),
				(a, b) -> a
			));
		this.bladeRedis = bladeRedis;
	}

	public TradingSignalListResponseVO querySignals(TradingSignalQuery query) {
		TradingSignalQuery safeQuery = query != null ? query : new TradingSignalQuery();
		String category = StringUtils.hasText(safeQuery.getCategory()) ? safeQuery.getCategory().trim().toLowerCase(Locale.ROOT) : "forex";
		String lang = StringUtils.hasText(safeQuery.getLang()) ? safeQuery.getLang() : "zh-CN";

		String configuredCode = resolveActiveProviderCode();
		TradingSignalProvider primary = providerMap.get(configuredCode);
		TradingSignalProvider mockProvider = providerMap.get(MockTradingSignalProvider.CODE);

		String effectiveCode = configuredCode;
		boolean fallback = false;
		List<TradingSignalVO> raw;

		if (primary == null || !primary.isConfigured()) {
			if (properties.isFallbackToMock() && mockProvider != null) {
				if (!MockTradingSignalProvider.CODE.equals(configuredCode)) {
					log.info("Trading signal provider '{}' is not configured, falling back to '{}'",
						configuredCode, MockTradingSignalProvider.CODE);
				}
				effectiveCode = MockTradingSignalProvider.CODE;
				fallback = !MockTradingSignalProvider.CODE.equals(configuredCode);
				raw = fetchWithCache(mockProvider, category, lang);
			} else {
				throw new IllegalStateException("Trading signal provider '" + configuredCode + "' is not configured");
			}
		} else {
			try {
				raw = fetchWithCache(primary, category, lang);
				fallback = MockTradingSignalProvider.CODE.equals(primary.getCode());
			} catch (Exception ex) {
				log.error("Trading signal provider '{}' failed: {}", primary.getCode(), ex.getMessage(), ex);
				if (properties.isFallbackToMock() && mockProvider != null && primary != mockProvider) {
					effectiveCode = MockTradingSignalProvider.CODE;
					fallback = true;
					raw = fetchWithCache(mockProvider, category, lang);
				} else {
					throw ex;
				}
			}
		}

		List<TradingSignalVO> filtered = applyFilters(raw, category, safeQuery.getKeyword());
		return TradingSignalListResponseVO.builder()
			.provider(effectiveCode)
			.fallback(fallback)
			.category(category)
			.serverTime(System.currentTimeMillis())
			.items(filtered)
			.build();
	}

	public Map<String, Object> getProviderMeta() {
		String configuredCode = resolveActiveProviderCode();
		TradingSignalProvider primary = providerMap.get(configuredCode);
		Map<String, Object> meta = new LinkedHashMap<>();
		meta.put("configuredProvider", configuredCode);
		meta.put("primaryReady", primary != null && primary.isConfigured());
		meta.put("fallbackToMock", properties.isFallbackToMock());
		meta.put("availableProviders", new ArrayList<>(providerMap.keySet()));
		return meta;
	}

	private List<TradingSignalVO> fetchWithCache(TradingSignalProvider provider, String category, String lang) {
		String keyCat = MockTradingSignalProvider.CODE.equals(provider.getCode()) ? "all" : category;
		String cacheKey = REDIS_PREFIX + provider.getCode() + ":" + safeKeyPart(lang) + ":" + safeKeyPart(keyCat);
		String cached = getCached(cacheKey);
		if (StringUtils.hasText(cached)) {
			try {
				List<TradingSignalVO> parsed = JSON.parseArray(cached, TradingSignalVO.class);
				if (parsed != null) return parsed;
			} catch (Exception ex) {
				log.warn("Failed to deserialize cached trading signals for key={}: {}", cacheKey, ex.getMessage());
			}
		}

		TradingSignalQuery upstream = new TradingSignalQuery();
		upstream.setCategory(category);
		upstream.setLang(lang);
		List<TradingSignalVO> fetched = provider.fetchSignals(upstream);
		if (fetched == null) fetched = Collections.emptyList();
		putCached(cacheKey, JSON.toJSONString(fetched), Math.max(15L, properties.getCacheTtlSeconds()));
		return fetched;
	}

	private static List<TradingSignalVO> applyFilters(List<TradingSignalVO> items, String category, String keyword) {
		if (items == null || items.isEmpty()) return Collections.emptyList();
		String kw = StringUtils.hasText(keyword) ? keyword.trim().toLowerCase(Locale.ROOT) : null;
		return items.stream()
			.filter(item -> {
				if (kw != null) {
					// When searching by keyword, match across the selected category (or all if category=all)
					String hay = ((item.getSymbol() != null ? item.getSymbol() : "") + " "
						+ (item.getTradeSymbol() != null ? item.getTradeSymbol() : "")).toLowerCase(Locale.ROOT);
					if (!hay.contains(kw)) {
						return false;
					}
				}
				if (!"all".equalsIgnoreCase(category) && kw == null) {
					String itemCat = item.getCategory() != null ? item.getCategory().toLowerCase(Locale.ROOT) : "";
					if (!category.equalsIgnoreCase(itemCat)) {
						return false;
					}
				}
				return true;
			})
			.collect(Collectors.toList());
	}

	private String resolveActiveProviderCode() {
		String configured = properties.getProvider();
		return StringUtils.hasText(configured) ? configured.trim().toLowerCase(Locale.ROOT) : "tradingcentral";
	}

	private static String safeKeyPart(String val) {
		return StringUtils.hasText(val) ? val.trim().replace(' ', '_') : "_";
	}

	private String getCached(String key) {
		if (bladeRedis != null) {
			try {
				Object val = bladeRedis.get(key);
				if (val instanceof String s && StringUtils.hasText(s)) return s;
			} catch (Exception ex) {
				log.debug("Redis read unavailable for key={}: {}", key, ex.getMessage());
			}
		}
		LocalCacheEntry entry = localCache.get(key);
		if (entry != null) {
			if (System.currentTimeMillis() < entry.expireAtMs()) return entry.payload();
			localCache.remove(key);
		}
		return null;
	}

	private void putCached(String key, String payload, long ttlSeconds) {
		if (bladeRedis != null) {
			try {
				bladeRedis.setEx(key, payload, Duration.ofSeconds(ttlSeconds));
			} catch (Exception ex) {
				log.debug("Redis write unavailable for key={}: {}", key, ex.getMessage());
			}
		}
		if (localCache.size() > 200) localCache.clear();
		localCache.put(key, new LocalCacheEntry(payload, System.currentTimeMillis() + ttlSeconds * 1000L));
	}
}
