package org.trade.market.onezero.conf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.trade.market.onezero.market.Stream;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class OnezeroConnectStart {

	@Autowired
	@Qualifier("OnezeroMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	/** 连接信息 Map */
	public static Map<String, OnezeroConnectInfo> infoMap = new HashMap<>();
	/** 连接 Stream Map */
	public static ConcurrentHashMap<String, Stream> marketMap = new ConcurrentHashMap<>();

	/**
	 * 初始化启动连接
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void initConnect() {
		quoteSourceMarketService.startConnect(null);
	}

}
