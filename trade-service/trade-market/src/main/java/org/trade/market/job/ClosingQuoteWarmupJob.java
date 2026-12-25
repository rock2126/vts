package org.trade.market.job;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.util.SpreadQuoteCalculator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 仅补缺失（HSETNX）预热纯展示收盘报价 {@code market:display:closing-quotes}。
 *
 * <p>安全说明：下游 {@code trade-core}（下单/限价/止盈止损/库存费）直接读取 {@code market:spread:price}
 * 且未在后端统一校验时间戳新鲜度，因此预热仅写入纯展示 Hash {@code market:display:closing-quotes}，
 * 绝不写入 {@code market:spread:price}，也绝不伪造 {@code now} 时间戳。
 */
@Slf4j
@Component
public class ClosingQuoteWarmupJob {

	public static final String DISPLAY_CLOSING_QUOTES_KEY = "market:display:closing-quotes";
	private static final ZoneId SESSION_ZONE = ZoneId.of("America/New_York");
	private static final LocalTime SESSION_ANCHOR_TIME = LocalTime.of(17, 0);

	@Autowired
	private BladeRedis bladeRedis;

	@Scheduled(fixedDelay = 30_000L, initialDelay = 10_000L)
	public void warmupMissingClosingQuotes() {
		try {
			int warmed = warmupOnce();
			if (warmed > 0) {
				log.info("DISPLAY_CLOSING_QUOTES 缺失预热完成，新增 {} 条", warmed);
			}
		} catch (Exception e) {
			log.error("DISPLAY_CLOSING_QUOTES 预热异常: ", e);
		}
	}

	int warmupOnce() {
		HashOperations<String, Object, Object> bladeHash = bladeRedis.getHashOps();
		HashOperations<String, String, String> stringHash = bladeRedis.getStringRedisTemplate().opsForHash();
		Map<Object, Object> symbolConfs = bladeHash.entries(RedisKey.MARKET_SYMBOL_CONF);
		if (symbolConfs == null || symbolConfs.isEmpty()) {
			return 0;
		}
		Map<Object, Object> groupConfs = bladeHash.entries(RedisKey.TRADE_GROUP_SYMBOL_CONF);
		if (groupConfs == null || groupConfs.isEmpty()) {
			return 0;
		}
		Map<Object, Object> latestPrices = bladeHash.entries(RedisKey.MARKET_LATEST_PRICE);
		if (latestPrices == null || latestPrices.isEmpty()) {
			return 0;
		}
		Set<String> existingFields = stringHash.keys(DISPLAY_CLOSING_QUOTES_KEY);
		AtomicInteger added = new AtomicInteger();

		for (Map.Entry<Object, Object> entry : symbolConfs.entrySet()) {
			if (!(entry.getKey() instanceof String symbol) || entry.getValue() == null) {
				continue;
			}
			String symbolConfStr = entry.getValue().toString();
			if (!JSON.isValidObject(symbolConfStr)) {
				continue;
			}
			JSONObject symbolConfJson = JSON.parseObject(symbolConfStr);
			// 7x24 加密货币不写入收盘展示缓存
			if ("CRYPTO".equalsIgnoreCase(symbolConfJson.getString("classify"))
				|| "10".equals(symbolConfJson.getString("classify"))) {
				continue;
			}
			BigDecimal symbolDecimal = symbolConfJson.getBigDecimal("symbolDecimal");
			JSONArray accountGroupIds = symbolConfJson.getJSONArray("accountGroupIds");
			if (symbolDecimal == null || accountGroupIds == null || accountGroupIds.isEmpty()) {
				continue;
			}
			Object latestObj = latestPrices.get(symbol);
			if (latestObj == null || !JSON.isValidObject(latestObj.toString())) {
				continue;
			}
			JSONObject priceData = JSON.parseObject(latestObj.toString()).getJSONObject("priceData");
			if (priceData == null) {
				continue;
			}
			BigDecimal rawBid = priceData.getBigDecimal("buy");
			BigDecimal rawAsk = priceData.getBigDecimal("sell");
			Long quoteId = priceData.getLong("id");
			if (rawBid == null || rawAsk == null || quoteId == null || quoteId <= 0L
				|| rawBid.compareTo(BigDecimal.ZERO) <= 0 || rawAsk.compareTo(rawBid) < 0) {
				continue;
			}
			long sessionStart = computeSessionStartMs(quoteId);
			for (int i = 0; i < accountGroupIds.size(); i++) {
				Long groupId = accountGroupIds.getLong(i);
				if (groupId == null) {
					continue;
				}
				String field = symbol + "-" + groupId;
				if (existingFields != null && existingFields.contains(field)) {
					continue;
				}
				Object groupConfObj = groupConfs.get(field);
				if (groupConfObj == null || !JSON.isValidObject(groupConfObj.toString())) {
					continue;
				}
				String spreadConfStr = JSON.parseObject(groupConfObj.toString()).getString("spreadConf");
				BigDecimal[] spreadPrices = SpreadQuoteCalculator.applyTopOfBookSpread(spreadConfStr, rawBid, rawAsk, symbolDecimal);
				if (spreadPrices == null) {
					continue;
				}
				JSONObject payload = new JSONObject();
				payload.put("sessionStart", sessionStart);
				payload.put("id", quoteId);
				payload.put("buy", spreadPrices[0].stripTrailingZeros().toPlainString());
				payload.put("sell", spreadPrices[1].stripTrailingZeros().toPlainString());
				// HSETNX：绝不覆盖既有收盘报价或并发写入
				if (Boolean.TRUE.equals(stringHash.putIfAbsent(DISPLAY_CLOSING_QUOTES_KEY, field, payload.toJSONString()))) {
					added.incrementAndGet();
				}
			}
		}
		return added.get();
	}

	static long computeSessionStartMs(long quoteTimeMs) {
		ZonedDateTime ny = Instant.ofEpochMilli(quoteTimeMs).atZone(SESSION_ZONE);
		LocalDate sessionDate = ny.toLocalTime().isBefore(SESSION_ANCHOR_TIME) ? ny.toLocalDate().minusDays(1) : ny.toLocalDate();
		return ZonedDateTime.of(sessionDate, SESSION_ANCHOR_TIME, SESSION_ZONE).toInstant().toEpochMilli();
	}
}
