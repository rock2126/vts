package org.trade.market.onezero.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.onezero.conf.OnezeroConnectInfo;
import org.trade.market.onezero.conf.OnezeroConnectStart;
import org.trade.market.service.IDsMarketService;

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
	private IDsMarketService dsMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听（每20秒执行一次）
	 */
	@Scheduled(cron = "0/20 * * * * ? ")
	public void connectMonitor() {
		Set<Map.Entry<String, OnezeroConnectInfo>> entrySet = OnezeroConnectStart.infoMap.entrySet();
		for (Map.Entry<String, OnezeroConnectInfo> entry : entrySet) {
			String datasource = entry.getKey();
			Long syncTime = syncTimeMap.get(datasource);
			if (syncTime == null) {
				syncTime = System.currentTimeMillis();
				syncTimeMap.put(datasource, syncTime);
			}
			log.info("{} OneZero 行情同步时间：{}", datasource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			OnezeroConnectInfo onezeroConnectInfo = entry.getValue();
			// 超过超时时间没有行情，重新连接
			if (dValue > onezeroConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", datasource, onezeroConnectInfo.getTimeout() / 1000 / 60);
				// 重置同步时间
				syncTimeMap.put(datasource, System.currentTimeMillis());
				dsMarketService.reConnect(onezeroConnectInfo.getDatasource());
			}
		}
	}
}
