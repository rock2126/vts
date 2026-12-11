package org.trade.market.news.service;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.trade.market.news.config.MarketNewsProperties;
import org.trade.market.news.dto.MarketNewsQuery;
import org.trade.market.news.provider.MarketNewsProvider;
import org.trade.market.news.provider.MockMarketNewsProvider;
import org.trade.market.news.vo.MarketNewsItemVO;
import org.trade.market.news.vo.MarketNewsListResponseVO;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Market news orchestration service using the Provider Adapter pattern.
 */
@Slf4j
@Service
public class MarketNewsService {

	private static final String REDIS_PREFIX = "market:news:";

	private final MarketNewsProperties properties;
	private final Map<String, MarketNewsProvider> providerMap;
	private final BladeRedis bladeRedis;
	private final ConcurrentHashMap<String, LocalCacheEntry> localCache = new ConcurrentHashMap<>();

	private record LocalCacheEntry(String payload, long expireAtMs) {}

	public MarketNewsService(
		MarketNewsProperties properties,
		List<MarketNewsProvider> providers,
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

	public MarketNewsListResponseVO queryNews(MarketNewsQuery query) {
		MarketNewsQuery safeQuery = query != null ? query : new MarketNewsQuery();
		int page = safeQuery.getPage() != null && safeQuery.getPage() > 0 ? safeQuery.getPage() : 1;
		int pageSize = safeQuery.getPageSize() != null && safeQuery.getPageSize() > 0 ? Math.min(50, safeQuery.getPageSize()) : 6;
		String lang = StringUtils.hasText(safeQuery.getLang()) ? safeQuery.getLang() : "zh-CN";

		String configuredCode = resolveActiveProviderCode();
		MarketNewsProvider primary = providerMap.get(configuredCode);
		MarketNewsProvider mockProvider = providerMap.get(MockMarketNewsProvider.CODE);

		String effectiveCode = configuredCode;
		boolean fallback = false;
		List<MarketNewsItemVO> allItems;

		if (primary == null || !primary.isConfigured()) {
			if (properties.isFallbackToMock() && mockProvider != null) {
				if (!MockMarketNewsProvider.CODE.equals(configuredCode)) {
					log.info("Market news provider '{}' is not configured, falling back to '{}'",
						configuredCode, MockMarketNewsProvider.CODE);
				}
				effectiveCode = MockMarketNewsProvider.CODE;
				fallback = !MockMarketNewsProvider.CODE.equals(configuredCode);
				allItems = fetchAllWithCache(mockProvider, lang, safeQuery.getTag());
			} else {
				throw new IllegalStateException("Market news provider '" + configuredCode + "' is not configured");
			}
		} else {
			try {
				allItems = fetchAllWithCache(primary, lang, safeQuery.getTag());
				fallback = MockMarketNewsProvider.CODE.equals(primary.getCode());
			} catch (Exception ex) {
				log.error("Market news provider '{}' fetchNews failed: {}", primary.getCode(), ex.getMessage(), ex);
				if (properties.isFallbackToMock() && mockProvider != null && primary != mockProvider) {
					effectiveCode = MockMarketNewsProvider.CODE;
					fallback = true;
					allItems = fetchAllWithCache(mockProvider, lang, safeQuery.getTag());
				} else {
					throw ex;
				}
			}
		}

		List<MarketNewsItemVO> filtered = applyTagFilter(allItems, safeQuery.getTag());
		int total = filtered.size();
		int fromIndex = Math.min(total, (page - 1) * pageSize);
		int toIndex = Math.min(total, fromIndex + pageSize);
		List<MarketNewsItemVO> pageItems = filtered.subList(fromIndex, toIndex);

		return MarketNewsListResponseVO.builder()
			.provider(effectiveCode)
			.fallback(fallback)
			.page(page)
			.pageSize(pageSize)
			.total(total)
			.hasMore(toIndex < total)
			.serverTime(System.currentTimeMillis())
			.items(new ArrayList<>(pageItems))
			.build();
	}

	public MarketNewsItemVO queryNewsDetail(String id, String lang) {
		String safeLang = StringUtils.hasText(lang) ? lang : "zh-CN";
		String configuredCode = resolveActiveProviderCode();
		MarketNewsProvider primary = providerMap.get(configuredCode);
		MarketNewsProvider mockProvider = providerMap.get(MockMarketNewsProvider.CODE);

		if (primary == null || !primary.isConfigured()) {
			if (properties.isFallbackToMock() && mockProvider != null) {
				return fetchDetailWithCache(mockProvider, id, safeLang);
			}
			throw new IllegalStateException("Market news provider '" + configuredCode + "' is not configured");
		}
		try {
			return fetchDetailWithCache(primary, id, safeLang);
		} catch (Exception ex) {
			log.error("Market news provider '{}' fetchNewsDetail failed for id={}: {}", primary.getCode(), id, ex.getMessage(), ex);
			if (properties.isFallbackToMock() && mockProvider != null && primary != mockProvider) {
				return fetchDetailWithCache(mockProvider, id, safeLang);
			}
			throw ex;
		}
	}

	public Map<String, Object> getProviderMeta() {
		String configuredCode = resolveActiveProviderCode();
		MarketNewsProvider primary = providerMap.get(configuredCode);
		Map<String, Object> meta = new LinkedHashMap<>();
		meta.put("configuredProvider", configuredCode);
		meta.put("primaryReady", primary != null && primary.isConfigured());
		meta.put("fallbackToMock", properties.isFallbackToMock());
		meta.put("availableProviders", new ArrayList<>(providerMap.keySet()));
		return meta;
	}

	private List<MarketNewsItemVO> fetchAllWithCache(MarketNewsProvider provider, String lang, String tag) {
		String keyTag = MockMarketNewsProvider.CODE.equals(provider.getCode()) ? "all" : safeKeyPart(tag);
		String cacheKey = REDIS_PREFIX + "list:" + provider.getCode() + ":" + safeKeyPart(lang) + ":" + keyTag;
		String cached = getCached(cacheKey);
		if (StringUtils.hasText(cached)) {
			try {
				List<MarketNewsItemVO> parsed = JSON.parseArray(cached, MarketNewsItemVO.class);
				if (parsed != null) {
					return parsed;
				}
			} catch (Exception ex) {
				log.warn("Failed to deserialize cached news list for key={}: {}", cacheKey, ex.getMessage());
			}
		}

		MarketNewsQuery upstream = new MarketNewsQuery();
		upstream.setLang(lang);
		upstream.setTag(MockMarketNewsProvider.CODE.equals(provider.getCode()) ? null : tag);
		upstream.setPage(1);
		upstream.setPageSize(50);

		List<MarketNewsItemVO> fetched = provider.fetchNews(upstream);
		if (fetched == null) {
			fetched = Collections.emptyList();
		}
		fetched = fetched.stream()
			.sorted(Comparator.comparing(MarketNewsItemVO::getPublishedTimestamp, Comparator.nullsLast(Comparator.reverseOrder())))
			.collect(Collectors.toList());

		putCached(cacheKey, JSON.toJSONString(fetched), Math.max(10L, properties.getCacheTtlSeconds()));
		return fetched;
	}

	private MarketNewsItemVO fetchDetailWithCache(MarketNewsProvider provider, String id, String lang) {
		String cacheKey = REDIS_PREFIX + "detail:" + provider.getCode() + ":" + safeKeyPart(lang) + ":" + safeKeyPart(id);
		String cached = getCached(cacheKey);
		if (StringUtils.hasText(cached)) {
			try {
				MarketNewsItemVO parsed = JSON.parseObject(cached, MarketNewsItemVO.class);
				if (parsed != null) {
					return parsed;
				}
			} catch (Exception ex) {
				log.warn("Failed to deserialize cached news detail for key={}: {}", cacheKey, ex.getMessage());
			}
		}

		MarketNewsItemVO detail = provider.fetchNewsDetail(id, lang);
		if (detail != null) {
			putCached(cacheKey, JSON.toJSONString(detail), Math.max(30L, properties.getDetailCacheTtlSeconds()));
		}
		return detail;
	}

	private static List<MarketNewsItemVO> applyTagFilter(List<MarketNewsItemVO> items, String tag) {
		if (!StringUtils.hasText(tag) || items == null || items.isEmpty()) {
			return items != null ? items : Collections.emptyList();
		}
		String needle = tag.trim().toLowerCase(Locale.ROOT);
		String normalizedCode = needle.replace("/", "").replace(" ", "");
		return items.stream()
			.filter(item -> {
				if (item.getTagCodes() != null) {
					for (String code : item.getTagCodes()) {
						if (code != null && code.toLowerCase(Locale.ROOT).equals(normalizedCode)) {
							return true;
						}
					}
				}
				if (item.getTags() != null) {
					for (String t : item.getTags()) {
						if (t != null && t.toLowerCase(Locale.ROOT).contains(needle)) {
							return true;
						}
					}
				}
				return false;
			})
			.collect(Collectors.toList());
	}

	private String resolveActiveProviderCode() {
		String configured = properties.getProvider();
		return StringUtils.hasText(configured) ? configured.trim().toLowerCase(Locale.ROOT) : "fxstreet";
	}

	private static String safeKeyPart(String val) {
		return StringUtils.hasText(val) ? val.trim().replace(' ', '_') : "_";
	}

	private String getCached(String key) {
		if (bladeRedis != null) {
			try {
				Object val = bladeRedis.get(key);
				if (val instanceof String s && StringUtils.hasText(s)) {
					return s;
				}
			} catch (Exception ex) {
				log.debug("Redis read unavailable for key={}: {}", key, ex.getMessage());
			}
		}
		LocalCacheEntry entry = localCache.get(key);
		if (entry != null) {
			if (System.currentTimeMillis() < entry.expireAtMs()) {
				return entry.payload();
			}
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
		if (localCache.size() > 300) {
			localCache.clear();
		}
		localCache.put(key, new LocalCacheEntry(payload, System.currentTimeMillis() + ttlSeconds * 1000L));
	}
}
