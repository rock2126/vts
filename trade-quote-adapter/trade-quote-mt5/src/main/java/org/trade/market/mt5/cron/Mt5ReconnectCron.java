package org.trade.market.mt5.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.mt5.conf.Mt5ConnectInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步行情定时监听
 */
@Slf4j
@Component
public class Mt5ReconnectCron {

	@Autowired
	@Qualifier("Mt5MarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor(){
		Set<Map.Entry<String, Mt5ConnectInfo>> entrySet = Mt5ConnectStart.infoMap.entrySet();
		for (Map.Entry<String, Mt5ConnectInfo> entry : entrySet) {
			String quoteSource = entry.getKey();
			Long syncTime = syncTimeMap.get(quoteSource);
			if (syncTime == null) {
				syncTime= System.currentTimeMillis();
				syncTimeMap.put(quoteSource, syncTime);
			}
			log.info("{} 行情同步时间：{}", quoteSource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			Mt5ConnectInfo mt5ConnectInfo = entry.getValue();
			// 超过3分钟没有行情，重新链接
			if (dValue > mt5ConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", quoteSource, mt5ConnectInfo.getTimeout()/1000/60);
				// TODO 记录重启次数
				syncTimeMap.put(quoteSource, System.currentTimeMillis());

				quoteSourceMarketService.reConnect(mt5ConnectInfo.getQuoteSourceCode());
			}
		}

		// 心跳连接
		Enumeration<String> mt5Keys = Mt5ConnectStart.marketMap.keys();
		while (mt5Keys.hasMoreElements()) {
			String key = mt5Keys.nextElement();
			MT5API mt5API = Mt5ConnectStart.marketMap.get(key);
			boolean b = mt5API.PingPong();
		}
	}

}
