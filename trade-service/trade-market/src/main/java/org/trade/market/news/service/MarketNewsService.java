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
import org.trade.market.news.provider.WorkerMarketNewsProvider;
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

		MarketNewsProvider primary = requireConfiguredProvider();
		List<MarketNewsItemVO> allItems = fetchAllWithCache(primary, safeQuery, lang);
		List<MarketNewsItemVO> filtered = applyTagFilter(allItems, safeQuery.getTag());

		int total = filtered.size();
		int fromIndex = Math.min(total, (page - 1) * pageSize);
		int toIndex = Math.min(total, fromIndex + pageSize);
		List<MarketNewsItemVO> pageItems = filtered.subList(fromIndex, toIndex);

		return MarketNewsListResponseVO.builder()
			.provider(primary.getCode())
			.fallback(false)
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
		MarketNewsProvider primary = requireConfiguredProvider();
		return fetchDetailWithCache(primary, id, safeLang);
	}

	public Map<String, Object> getProviderMeta() {
		String configuredCode = resolveActiveProviderCode();
		MarketNewsProvider primary = providerMap.get(configuredCode);
		Map<String, Object> meta = new LinkedHashMap<>();
		meta.put("configuredProvider", configuredCode);
		meta.put("primaryReady", primary != null && primary.isConfigured());
		meta.put("availableProviders", new ArrayList<>(providerMap.keySet()));
		return meta;
	}

	private MarketNewsProvider requireConfiguredProvider() {
		String configuredCode = resolveActiveProviderCode();
		MarketNewsProvider primary = providerMap.get(configuredCode);
		if (primary == null || !primary.isConfigured()) {
			throw new IllegalStateException("Market news provider '" + configuredCode + "' is not configured");
		}
		return primary;
	}

	private List<MarketNewsItemVO> fetchAllWithCache(MarketNewsProvider provider, MarketNewsQuery query, String lang) {
		String cacheKey = REDIS_PREFIX + "list:" + provider.getCode() + ":" + safeKeyPart(lang)
			+ ":" + safeKeyPart(query.getTier()) + ":" + safeKeyPart(query.getSentiment()) + ":" + safeKeyPart(query.getKeyword());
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
		upstream.setKeyword(query.getKeyword());
		upstream.setSentiment(query.getSentiment());
		upstream.setTier(query.getTier());
		upstream.setPage(1);
		upstream.setPageSize(80);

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
				if (item.getTitle() != null && item.getTitle().toLowerCase(Locale.ROOT).contains(needle)) {
					return true;
				}
				return false;
			})
			.collect(Collectors.toList());
	}

	private String resolveActiveProviderCode() {
		String configured = properties.getProvider();
		return StringUtils.hasText(configured) ? configured.trim().toLowerCase(Locale.ROOT) : WorkerMarketNewsProvider.CODE;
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
				log.debug("Redis read unavailable for key={}, using local cache: {}", key, ex.getMessage());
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
				log.debug("Redis write unavailable for key={}, storing in local cache: {}", key, ex.getMessage());
			}
		}
		if (localCache.size() > 300) {
			localCache.clear();
		}
		localCache.put(key, new LocalCacheEntry(payload, System.currentTimeMillis() + ttlSeconds * 1000L));
	}
}
