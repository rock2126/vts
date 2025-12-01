package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.service.IKlineService;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.vo.SaveKlineVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * 统计高开低收
 */
@Slf4j
@Component
public class CountKlineCron {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IKlineService klineService;
	@Autowired
	private ISymbolKlineService symbolKlineService;

	/** 上次统计K线收盘价 */
	private Map<String, BigDecimal> lastKlineCloseMap = new HashMap<>();

	/**
	 * 统计1分钟K高开低收
	 */
	@Scheduled(cron = "1 * * * * ?")	// 每分钟第1秒开始统计K线
	public void countMinKline(){
		StringBuilder strBuilder = new StringBuilder();
		// 当前统计K线时间
		long timestamp = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).toEpochSecond(ZoneOffset.of("+08:00"));
		long nowStatisTime = timestamp * 1000;

		// 将redis中收集的1分钟报价数据的key根据品种分类
		Map<String, List<Long>> minPriceKey = new HashMap<>();
		Set<String> keys = bladeRedis.keys(RedisKey.MARKET_PRICE_1MIN + ":*");
		for (String key : keys) {
			String[] split = key.split(":");
			if (split.length == 5) {
				String symbol = split[3];
				long minTimestamp = Long.parseLong(split[4]);
				List<Long> timeList = minPriceKey.containsKey(symbol) ? minPriceKey.get(symbol) : new ArrayList<>();
				timeList.add(minTimestamp);
				minPriceKey.put(symbol, timeList);
			}
		}
		// 遍历品种，将报价时间按顺序统计1分钟K线，并根据1分钟K线更新其他K线
		Map<String, BigDecimal> nowKlineCloseMap = new HashMap<>();
		for (String symbol : minPriceKey.keySet()) {
			List<Long> timeList = minPriceKey.get(symbol);
			if (timeList != null && timeList.size() > 0) {
				timeList.sort(Comparator.naturalOrder()); // 按自然顺序（升序）
				for (Long keyTime : timeList) {
					try {
						if (keyTime < nowStatisTime) {
							String key = RedisKey.MARKET_PRICE_1MIN + ":" + symbol + ":" + keyTime;

							// 查询上一根K线收盘价
							long lastKlineTime = keyTime - 60000;
							BigDecimal lastClose = null;
							if (lastKlineCloseMap.containsKey(symbol + "-" + lastKlineTime)) lastClose = lastKlineCloseMap.get(symbol + "-" + lastKlineTime);
							else {
								// 根据 keyTime-60000 查询上一根K线的收盘价，如果不存在则以当前第一个报价为开盘价
								SymbolKlineEntity lastSymbolKline = symbolKlineService.queryRecordKline(symbol, KlineTypeEnum.MIN1.getCode(), lastKlineTime);
								if (lastSymbolKline != null) lastClose = lastSymbolKline.getClose();
							}

							// 统计1分钟高开低收
							List<Object> priceRange = bladeRedis.getListOps().range(key, 0, Long.MAX_VALUE);
							if (priceRange != null && priceRange.size() > 0) {
								String openStr = ((BigDecimal) priceRange.get(0)).stripTrailingZeros().toPlainString();
								BigDecimal open = lastClose == null ? new BigDecimal(openStr) : lastClose;	// 上一根K线收盘价是否存在
								BigDecimal high = new BigDecimal(openStr);
								BigDecimal low = new BigDecimal(openStr);
								BigDecimal close = (BigDecimal) priceRange.get(priceRange.size() - 1);
								for (Object obj : priceRange) {
									BigDecimal bigDecimal = new BigDecimal(String.valueOf(obj));
									if (high.compareTo(bigDecimal) < 0) high = bigDecimal;
									if (low.compareTo(bigDecimal) > 0) low = bigDecimal;
								}
								klineService.updateAllKline(symbol, keyTime, high, open, low, close);
								nowKlineCloseMap.put(symbol + "-" + keyTime, close);
								strBuilder.append(symbol).append(": ").append(keyTime).append(",").append(open).append(",").append(high).append(",").append(low).append(",").append(close).append("; ");
							}

							// 清理
							bladeRedis.del(key);
						}
					} catch (Exception e) {
						log.error("异常 Exception: ", e);
					}
				}
			}
		}
		// 清理上次K线收盘价，将本次赋值
		lastKlineCloseMap.clear();
		lastKlineCloseMap = nowKlineCloseMap;
		log.info("统计1分钟K线：{}", strBuilder.toString());
	}

}
