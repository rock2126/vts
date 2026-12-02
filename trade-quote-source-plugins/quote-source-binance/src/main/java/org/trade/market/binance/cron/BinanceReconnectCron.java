package org.trade.market.binance.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.binance.conf.BinanceConnectInfo;
import org.trade.market.binance.conf.BinanceConnectStart;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步行情定时监听
 */
@Slf4j
@Component
public class BinanceReconnectCron {

	@Autowired
	@Qualifier("BinanceMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();
	/** 每次订阅的身份标记，隔离旧连接延迟到达的关闭/失败回调。 */
	public static final ConcurrentHashMap<String, Object> subscriptionTokens = new ConcurrentHashMap<>();

	public static void connectionEnded(String symbolKey, Object token) {
		subscriptionTokens.computeIfPresent(symbolKey, (key, currentToken) -> {
			// 明确断开后无需等待无行情超时，下一轮20秒检查只恢复该品种。
			if (currentToken == token) syncTimeMap.put(key, 0L);
			return currentToken;
		});
	}

	/**
	 * 同步行情定时监听（按品种粒度检测，避免单个品种流中断被其他品种掩盖）
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		// 快照 connectionMap keySet，避免迭代时并发修改
		List<String> symbolKeys = new ArrayList<>(BinanceConnectStart.connectionMap.keySet());
		for (String symbolKey : symbolKeys) {
			// symbolKey 格式：binance3-btcusdt
			int idx = symbolKey.indexOf("-");
			if (idx < 0) continue;
			String quoteSource = symbolKey.substring(0, idx);
			String symbol = symbolKey.substring(idx + 1);

			BinanceConnectInfo binanceConnectInfo = BinanceConnectStart.infoMap.get(quoteSource);
			if (binanceConnectInfo == null) continue;

			Long syncTime = syncTimeMap.get(symbolKey);
			if (syncTime == null) {
				syncTime = System.currentTimeMillis();
				syncTimeMap.put(symbolKey, syncTime);
			}
			log.info("{} 行情同步时间：{}", symbolKey, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			// 明确断开或超过无行情阈值时，只重新订阅该品种
			if (dValue > binanceConnectInfo.getTimeout()) {
				log.info("{} 连接断开或行情超时（无行情阈值{}秒），重新订阅", symbolKey, binanceConnectInfo.getTimeout()/1000);
				// 重置同步时间
				syncTimeMap.put(symbolKey, System.currentTimeMillis());
				// 重新订阅该品种（不影响其他正常品种）
				quoteSourceMarketService.subSymbol(quoteSource, symbol);
			}
		}
	}

}
