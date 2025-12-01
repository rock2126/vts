package org.trade.market.huobi.conf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.trade.market.huobi.huobi.client.MarketClient;
import org.trade.market.huobi.huobi.huobi.connection.HuobiWebSocketConnection;
import org.trade.market.service.IDsMarketService;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class HuobiConnectStart {

	@Autowired
	@Qualifier("HuobiMarketServiceImpl")
	private IDsMarketService dsMarketService;

	/** 连接信息Map */
	public static Map<String, HuobiConnectInfo> infoMap = new HashMap<>();
	/** 连接Stream Map */
	public static ConcurrentHashMap<String, MarketClient> marketMap = new ConcurrentHashMap<>();
	/** 连接Stream Map */
	public static ConcurrentHashMap<String, HuobiWebSocketConnection> connectionMap = new ConcurrentHashMap<>();
	/** 订阅品种 Map */
//	public static ConcurrentHashMap<String, Set<String>> subSymbolMap = new ConcurrentHashMap<>();

	/**
	 * 初始化启动连接
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void initConnect() {
		dsMarketService.startConnect(null);
	}

}
