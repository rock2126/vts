package org.trade.market.binance.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.binance.conf.BinanceConnectInfo;
import org.trade.market.binance.conf.BinanceConnectStart;
import org.trade.market.service.IDsMarketService;

import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步行情定时监听
 */
@Slf4j
@Component
public class BinanceReconnectCron {

	@Autowired
	@Qualifier("BinanceMarketServiceImpl")
	private IDsMarketService dsMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		Set<Map.Entry<String, BinanceConnectInfo>> entrySet = BinanceConnectStart.infoMap.entrySet();
		for (Map.Entry<String, BinanceConnectInfo> entry : entrySet) {
			String datasource = entry.getKey();
			Long syncTime = syncTimeMap.get(datasource);
			if (syncTime == null) {
				syncTime= System.currentTimeMillis();
				syncTimeMap.put(datasource, syncTime);
			}
			log.info("{} 行情同步时间：{}", datasource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			BinanceConnectInfo binanceConnectInfo = entry.getValue();
			// 超过3分钟没有行情，重新链接
			if (dValue > binanceConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", datasource, binanceConnectInfo.getTimeout()/1000/60);
				// 重置同步时间 TODO 记录重启次数
				syncTimeMap.put(datasource, System.currentTimeMillis());
				// 重新连接
				dsMarketService.reConnect(datasource);
			}
		}
	}

}
