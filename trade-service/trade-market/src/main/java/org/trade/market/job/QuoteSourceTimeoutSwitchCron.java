package org.trade.market.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.service.IQuoteSourceService;

import java.util.Enumeration;

/**
 * 行情源超时切换
 */
@Slf4j
@Component
public class QuoteSourceTimeoutSwitchCron {

	@Autowired
	private IQuoteSourceService quoteSourceService;

	/** 默认超时时间 */
	private Long defaultTimeout = 10000L;

	/**
	 * 行情源超时切换监听
	 */
	@Scheduled(cron = "0/3 * * * * ? ")	// 从0秒开始，每隔3秒运行一次
	public void switchTimedOutQuoteSource() {
		Long timeout = null;
		try { timeout = quoteSourceService.getTimeout();
		} catch (Exception e) { log.error("获取超时时间异常：{}", e.getMessage()); }
		if (timeout == null) timeout = defaultTimeout;
		else timeout = timeout * 1000;

		// 行情源报价延迟过高，置空排序，重新选择最优行情源
		Enumeration<String> keys = StaticCacheInfo.lastSymbolTimeMap.keys();
		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			try {
				Long lastPriceTime = StaticCacheInfo.lastSymbolTimeMap.get(key);
				long newTime = System.currentTimeMillis();
				if (lastPriceTime == null || (newTime - lastPriceTime) > timeout) {
					StaticCacheInfo.symbolQuoteSourcePriorityMap.remove(key);
					StaticCacheInfo.lastSymbolTimeMap.remove(key);
					log.info("{} 行情源超时切换!", key);
				}
			} catch (Exception e) {
				log.info("{} 行情源超时切换异常：{}", key, e.getMessage());
			}
		}
	}

}
