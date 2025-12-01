package org.trade.market.huobi.cron;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.market.huobi.conf.HuobiConnectInfo;
import org.trade.market.huobi.conf.HuobiConnectStart;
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
public class HuobiReconnectCron {

	@Autowired
	@Qualifier("HuobiMarketServiceImpl")
	private IDsMarketService dsMarketService;

	public static ConcurrentHashMap<String, Long> syncTimeMap = new ConcurrentHashMap<>();

	/**
	 * 同步行情定时监听
	 * TODO 火币行情源会存在多个连接，目前无法重启火币
	 */
	@Scheduled(cron = "0/20 * * * * ? ")	// 从0秒开始，每隔20秒运行一次
	public void connectMonitor() {
		Set<Map.Entry<String, HuobiConnectInfo>> entrySet = HuobiConnectStart.infoMap.entrySet();
		for (Map.Entry<String, HuobiConnectInfo> entry : entrySet) {
			String datasource = entry.getKey();
			Long syncTime = syncTimeMap.get(datasource);
			if (syncTime == null) {
				syncTime= System.currentTimeMillis();
				syncTimeMap.put(datasource, syncTime);
			}
			log.info("{} 行情同步时间：{}", datasource, DateUtil.format(new Date(syncTime), "yyyy-MM-dd HH:mm:ss"));
			long dValue = System.currentTimeMillis() - syncTime;

			HuobiConnectInfo huobiConnectInfo = entry.getValue();
			// 超过3分钟没有行情，重新链接
			if (dValue > huobiConnectInfo.getTimeout()) {
				log.info("---------------------------------------------- {} 超过{}分钟没有行情，断开重新链接! ----------------------------------------------", datasource, huobiConnectInfo.getTimeout()/1000/60);
				// 重置同步时间 TODO 记录重启次数
				syncTimeMap.put(datasource, System.currentTimeMillis());
				// 重新连接
				dsMarketService.reConnect(datasource);
			}
		}
	}

}
