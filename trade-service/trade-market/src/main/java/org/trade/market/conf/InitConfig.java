package org.trade.market.conf;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.context.annotation.Configuration;
import org.trade.market.service.IQuoteSourceService;
import org.trade.market.service.impl.KlineWriter;

import java.util.Set;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class InitConfig {

	private final BladeRedis bladeRedis;
	private final IQuoteSourceService quoteSourceService;
	private final KlineWriter klineWriter;

	@PostConstruct
	public void init() {
		quoteSourceService.clearOrUpdateRedisQuoteSource();
		quoteSourceService.refreshQuoteSourceSubscriptions();

		// 本地品种目录由定时任务异步加载。启动时直接读取已配置的品种。
		Set<Object> symbols = bladeRedis.getHashOps().keys(RedisKey.MARKET_SYMBOL_CONF);
		for (Object key : symbols) {
			String symbol = key.toString();
			try {
				klineWriter.refreshHistoryCaches(symbol);
			} catch (RuntimeException failure) {
				log.warn("初始化品种行情缓存失败 symbol={}", symbol, failure);
			}
		}
	}
}
