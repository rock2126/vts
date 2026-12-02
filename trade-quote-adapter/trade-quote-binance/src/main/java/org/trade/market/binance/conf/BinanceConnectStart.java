package org.trade.market.binance.conf;

import com.binance.connector.client.WebSocketStreamClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class BinanceConnectStart {

	@Autowired
	@Qualifier("BinanceMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	/** 连接信息Map */
	public static Map<String, BinanceConnectInfo> infoMap = new HashMap<>();
	/** 连接Stream Map */
	public static ConcurrentHashMap<String, WebSocketStreamClient> marketMap = new ConcurrentHashMap<>();
	/** 连接Stream Map */
	public static ConcurrentHashMap<String, Integer> connectionMap = new ConcurrentHashMap<>();
	/** 订阅品种 Map */
//	public static ConcurrentHashMap<String, Set<String>> subSymbolMap = new ConcurrentHashMap<>();

	/**
	 * 初始化启动连接
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void initConnect() {
		quoteSourceMarketService.startConnect(null);
	}

}
