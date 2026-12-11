package org.trade.market.calendar.service;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.trade.market.calendar.config.EconomicCalendarProperties;
import org.trade.market.calendar.dto.EconomicCalendarQuery;
import org.trade.market.calendar.provider.EconomicCalendarProvider;
import org.trade.market.calendar.provider.WorkerEconomicCalendarProvider;
import org.trade.market.calendar.vo.EconomicCalendarDetailVO;
import org.trade.market.calendar.vo.EconomicCalendarEventVO;
import org.trade.market.calendar.vo.EconomicCalendarListResponseVO;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Economic calendar orchestration service using the Provider Adapter pattern.
 * Routes requests to the configured {@link EconomicCalendarProvider} adapter (default: worker).
 */
@Slf4j
@Service
public class EconomicCalendarService {

	private static final String REDIS_PREFIX = "market:economic-calendar:";

	private final EconomicCalendarProperties properties;
	private final Map<String, EconomicCalendarProvider> providerMap;
	private final BladeRedis bladeRedis;
	private final ConcurrentHashMap<String, LocalCacheEntry> localCache = new ConcurrentHashMap<>();

	private record LocalCacheEntry(String payload, long expireAtMs) {}

	public EconomicCalendarService(
		EconomicCalendarProperties properties,
		List<EconomicCalendarProvider> providers,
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

	public EconomicCalendarListResponseVO queryEvents(EconomicCalendarQuery query) {
		EconomicCalendarQuery safeQuery = query != null ? query : new EconomicCalendarQuery();
		EconomicCalendarProvider primary = requireConfiguredProvider();
		List<EconomicCalendarEventVO> rawEvents = fetchEventsWithCache(primary, safeQuery);
		List<EconomicCalendarEventVO> filtered = applyFilters(rawEvents, safeQuery);
		return EconomicCalendarListResponseVO.builder()
			.provider(primary.getCode())
			.fallback(false)
			.serverTime(System.currentTimeMillis())
			.items(filtered)
			.build();
	}

	public EconomicCalendarDetailVO queryEventDetail(String eventId, String eventDateId, String lang) {
		String safeLang = StringUtils.hasText(lang) ? lang : "zh-CN";
		EconomicCalendarProvider primary = requireConfiguredProvider();
		return fetchDetailWithCache(primary, eventId, eventDateId, safeLang);
	}

	public Map<String, Object> getProviderMeta() {
		String configuredCode = resolveActiveProviderCode();
		EconomicCalendarProvider primary = providerMap.get(configuredCode);
		Map<String, Object> meta = new LinkedHashMap<>();
		meta.put("configuredProvider", configuredCode);
		meta.put("primaryReady", primary != null && primary.isConfigured());
		meta.put("availableProviders", new ArrayList<>(providerMap.keySet()));
		return meta;
	}

	private EconomicCalendarProvider requireConfiguredProvider() {
		String configuredCode = resolveActiveProviderCode();
		EconomicCalendarProvider primary = providerMap.get(configuredCode);
		if (primary == null || !primary.isConfigured()) {
			throw new IllegalStateException("Economic calendar provider '" + configuredCode + "' is not configured");
		}
		return primary;
	}

	private List<EconomicCalendarEventVO> fetchEventsWithCache(EconomicCalendarProvider provider, EconomicCalendarQuery query) {
		String cacheKey = buildEventsCacheKey(provider.getCode(), query);
		String cached = getCached(cacheKey);
		if (StringUtils.hasText(cached)) {
			try {
				List<EconomicCalendarEventVO> parsed = JSON.parseArray(cached, EconomicCalendarEventVO.class);
				if (parsed != null) {
					return parsed;
				}
			} catch (Exception ex) {
				log.warn("Failed to deserialize cached economic calendar events for key={}: {}", cacheKey, ex.getMessage());
			}
		}

		EconomicCalendarQuery upstreamQuery = new EconomicCalendarQuery();
		upstreamQuery.setFromUtc(query.getFromUtc());
		upstreamQuery.setToUtc(query.getToUtc());
		upstreamQuery.setLang(query.getLang());

		List<EconomicCalendarEventVO> fetched = provider.fetchEvents(upstreamQuery);
		if (fetched == null) {
			fetched = Collections.emptyList();
		}
		putCached(cacheKey, JSON.toJSONString(fetched), Math.max(10L, properties.getCacheTtlSeconds()));
		return fetched;
	}

	private EconomicCalendarDetailVO fetchDetailWithCache(
		EconomicCalendarProvider provider,
		String eventId,
		String eventDateId,
		String lang
	) {
		String cacheKey = REDIS_PREFIX + "detail:" + provider.getCode() + ":" + safeKeyPart(lang)
			+ ":" + safeKeyPart(eventId) + ":" + safeKeyPart(eventDateId);
		String cached = getCached(cacheKey);
		if (StringUtils.hasText(cached)) {
			try {
				EconomicCalendarDetailVO parsed = JSON.parseObject(cached, EconomicCalendarDetailVO.class);
				if (parsed != null) {
					return parsed;
				}
			} catch (Exception ex) {
				log.warn("Failed to deserialize cached economic calendar detail for key={}: {}", cacheKey, ex.getMessage());
			}
		}

		EconomicCalendarDetailVO detail = provider.fetchEventDetail(eventId, eventDateId, lang);
		if (detail != null) {
			putCached(cacheKey, JSON.toJSONString(detail), Math.max(30L, properties.getHistoryCacheTtlSeconds()));
		}
		return detail;
	}

	private List<EconomicCalendarEventVO> applyFilters(List<EconomicCalendarEventVO> events, EconomicCalendarQuery query) {
		if (events == null || events.isEmpty()) {
			return Collections.emptyList();
		}
		Set<String> countrySet = query.getCountries() == null ? Collections.emptySet() :
			query.getCountries().stream()
				.filter(StringUtils::hasText)
				.map(s -> s.trim().toUpperCase(Locale.ROOT))
				.collect(Collectors.toSet());

		Set<Integer> impactSet = query.getImpacts() == null ? Collections.emptySet() :
			query.getImpacts().stream()
				.filter(Objects::nonNull)
				.collect(Collectors.toSet());

		String eventType = StringUtils.hasText(query.getEventType())
			? query.getEventType().trim().toLowerCase(Locale.ROOT)
			: "all";

		String keyword = StringUtils.hasText(query.getKeyword())
			? query.getKeyword().trim().toLowerCase(Locale.ROOT)
			: null;

		return events.stream()
			.filter(item -> {
				if (!countrySet.isEmpty()) {
					String code = item.getCountryCode() != null ? item.getCountryCode().toUpperCase(Locale.ROOT) : "";
					if (!countrySet.contains(code)) {
						return false;
					}
				}
				if (!impactSet.isEmpty()) {
					if (item.getImpact() == null || !impactSet.contains(item.getImpact())) {
						return false;
					}
				}
				if (!"all".equals(eventType)) {
					String itemType = StringUtils.hasText(item.getEventType())
						? item.getEventType().toLowerCase(Locale.ROOT)
						: "economic";
					if (!eventType.equals(itemType)) {
						return false;
					}
				}
				if (keyword != null) {
					String hay = ((item.getName() != null ? item.getName() : "") + " "
						+ (item.getPeriod() != null ? item.getPeriod() : "") + " "
						+ (item.getCountryCode() != null ? item.getCountryCode() : "") + " "
						+ (item.getCountryName() != null ? item.getCountryName() : "")).toLowerCase(Locale.ROOT);
					if (!hay.contains(keyword)) {
						return false;
					}
				}
				return true;
			})
			.sorted(Comparator.comparing(
				EconomicCalendarEventVO::getTimestamp,
				Comparator.nullsLast(Comparator.naturalOrder())
			))
			.collect(Collectors.toList());
	}

	private String resolveActiveProviderCode() {
		String configured = properties.getProvider();
		return StringUtils.hasText(configured) ? configured.trim().toLowerCase(Locale.ROOT) : WorkerEconomicCalendarProvider.CODE;
	}

	private String buildEventsCacheKey(String providerCode, EconomicCalendarQuery query) {
		return REDIS_PREFIX + "events:" + providerCode + ":"
			+ safeKeyPart(query.getLang()) + ":"
			+ safeKeyPart(query.getFromUtc()) + ":"
			+ safeKeyPart(query.getToUtc());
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
		if (localCache.size() > 500) {
			localCache.clear();
		}
		localCache.put(key, new LocalCacheEntry(payload, System.currentTimeMillis() + ttlSeconds * 1000L));
	}
}
