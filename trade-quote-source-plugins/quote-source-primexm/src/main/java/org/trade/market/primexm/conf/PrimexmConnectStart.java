package org.trade.market.primexm.conf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.trade.market.primexm.market.Stream;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class PrimexmConnectStart {

	@Autowired
	@Qualifier("PrimexmMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	/** 连接信息Map */
	public static Map<String, PrimexmConnectInfo> infoMap = new HashMap<>();
	/** 连接Stream Map */
	public static ConcurrentHashMap<String, Stream> marketMap = new ConcurrentHashMap<>();
	/** 订阅品种 Map */
//	public static ConcurrentHashMap<String, Set<String>> subSymbolMap = new ConcurrentHashMap<>();

	/**
	 * 初始化启动连接
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void initConnect () {
		quoteSourceMarketService.startConnect(null);
	}

}
