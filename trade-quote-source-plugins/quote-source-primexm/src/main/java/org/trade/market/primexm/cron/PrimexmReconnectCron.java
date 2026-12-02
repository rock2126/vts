package org.trade.market.primexm.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.primexm.conf.PrimexmConnectInfo;
import org.trade.market.primexm.conf.PrimexmConnectStart;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步行情定时监听
 */
@Slf4j
@Component
public class PrimexmReconnectCron {

	@Autowired
	@Qualifier("PrimexmMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		Set<Map.Entry<String, PrimexmConnectInfo>> entrySet = PrimexmConnectStart.infoMap.entrySet();
		for (Map.Entry<String, PrimexmConnectInfo> entry : entrySet) {
			String quoteSource = entry.getKey();
			Long syncTime = syncTimeMap.get(quoteSource);
			if (syncTime == null) {
				syncTime= System.currentTimeMillis();
				syncTimeMap.put(quoteSource, syncTime);
			}
			log.info("{} 行情同步时间：{}", quoteSource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			PrimexmConnectInfo primexmConnectInfo = entry.getValue();
			// 超过3分钟没有行情，重新链接
			if (dValue > primexmConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", quoteSource, primexmConnectInfo.getTimeout()/1000/60);
				// 重置同步时间 TODO 记录重启次数
				syncTimeMap.put(quoteSource, System.currentTimeMillis());

				quoteSourceMarketService.reConnect(primexmConnectInfo.getQuoteSourceCode());
			}
		}
	}

}
