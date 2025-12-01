package org.trade.listener.ws;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.trade.listener.job.SubscribeMarketCron;

@Slf4j
@Component
public class WebSocketConnectCorn {

	@Autowired
	private WebSocketService webSocketService;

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

}
