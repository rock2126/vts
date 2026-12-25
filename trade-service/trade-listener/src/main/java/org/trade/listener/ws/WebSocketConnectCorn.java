package org.trade.listener.ws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.listener.conf.ListenerLeaderElector;
import org.trade.listener.job.SubscribeMarketCron;

@Slf4j
@Component
public class WebSocketConnectCorn {

	@Autowired
	private WebSocketService webSocketService;
	@Autowired(required = false)
	private ListenerLeaderElector leaderElector;

	/**
	 * 每10秒打印一次线程队列数量
	 */
//	@Scheduled(cron = "0/10 * * * * ?")
//	public void threadLQueueSize() {
//		log.warn(String.valueOf(WebSocketService.threadPool.getQueue().size()));
//	}

	/**
	 * 每5秒检查一次连接是否正常, 并发送心跳
	 */
	@Scheduled(cron = "0/10 * * * * ?")
	public void reconnect() {
		if (!isLeaderActive()) {
			if (Boolean.TRUE.equals(webSocketService.isConnected())) {
				log.warn("Trade-listener instance is in standby mode; disconnecting active WebSocket to prevent duplicate processing");
				webSocketService.disconnect();
			}
			if (!SubscribeMarketCron.symbolOldSet.isEmpty()) {
				SubscribeMarketCron.symbolOldSet.clear();
			}
			return;
		}
		if (webSocketService.isConnected()) {
			// 连接正常，发送心跳
			webSocketService.sendPing();
		} else {
			// 连接断开，重新连接
			webSocketService.disconnect();
			SubscribeMarketCron.symbolOldSet.clear();
			webSocketService.connect();
		}
	}

	private boolean isLeaderActive() {
		return leaderElector == null || leaderElector.tryAcquireOrRenew();
	}

}
