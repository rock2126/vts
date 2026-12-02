package org.trade.market.onezero.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.onezero.conf.OnezeroConnectInfo;
import org.trade.market.onezero.conf.OnezeroConnectStart;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OneZero 同步行情定时监听
 */
@Slf4j
@Component
public class OnezeroReconnectCron {

	@Autowired
	@Qualifier("OnezeroMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听（每20秒执行一次）
	 */
	@Scheduled(cron = "0/20 * * * * ? ")
	public void connectMonitor() {
		Set<Map.Entry<String, OnezeroConnectInfo>> entrySet = OnezeroConnectStart.infoMap.entrySet();
		for (Map.Entry<String, OnezeroConnectInfo> entry : entrySet) {
			String quoteSource = entry.getKey();
			Long syncTime = syncTimeMap.get(quoteSource);
			if (syncTime == null) {
				syncTime = System.currentTimeMillis();
				syncTimeMap.put(quoteSource, syncTime);
			}
			log.info("{} OneZero 行情同步时间：{}", quoteSource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			OnezeroConnectInfo onezeroConnectInfo = entry.getValue();
			// 超过超时时间没有行情，重新连接
			if (dValue > onezeroConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", quoteSource, onezeroConnectInfo.getTimeout() / 1000 / 60);
				// 重置同步时间
				syncTimeMap.put(quoteSource, System.currentTimeMillis());
				quoteSourceMarketService.reConnect(onezeroConnectInfo.getQuoteSourceCode());
			}
		}
	}
}
