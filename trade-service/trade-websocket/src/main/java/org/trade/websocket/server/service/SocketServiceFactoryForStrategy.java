package org.trade.websocket.server.service;

import org.trade.websocket.constant.SocketServiceConst;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Description Websocket 消息服务类 策略工厂
 * @Author zhaoxz
 * @Data 2021/12/26
 */
@Component
public class SocketServiceFactoryForStrategy {

	@Resource
	private Map<String, ISocketService> strategyMaps = new ConcurrentHashMap<>(3);


	/**
	 * 获取当前策略
	 *
	 * @param msgId
	 * @return
	 * @throws Exception
	 */
	public ISocketService getStrategy(String msgId) {
		ISocketService strategy = strategyMaps.get(String.format("%s%s", SocketServiceConst.WEBSOCKET_SERVICE_PRE, msgId));
		if (strategy == null) {
			strategy = strategyMaps.get(SocketServiceConst.WEBSOCKET_SERVICE_UNKNOWN);
		}
		return strategy;
	}

}
