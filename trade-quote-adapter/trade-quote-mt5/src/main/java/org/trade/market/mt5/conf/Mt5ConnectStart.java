package org.trade.market.mt5.conf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.trade.market.mt5.mt5.ConnectException;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 由于一台机器只能有一个 MT5 api 请求，统一在 MT5Util 中进行管理。
 */
@Slf4j
@Component
public class Mt5ConnectStart {

	@Autowired
	@Qualifier("Mt5MarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	/** 连接信息Map */
	public static Map<String, Mt5ConnectInfo> infoMap = new HashMap<>();
	/** 连接 Map */
	public static ConcurrentHashMap<String, MT5API> marketMap = new ConcurrentHashMap<>();
	/** 订阅品种 Map */
//	public static ConcurrentHashMap<String, Set<String>> subSymbolMap = new ConcurrentHashMap<>();

	/**
	 * 初始化 MT5 API
	 * 只能建立一个链接
	 * @return
	 */
	public static synchronized MT5API getInstanceApi(Mt5ConnectInfo mt5ConnectInfo) {
		String quoteSource = mt5ConnectInfo.getQuoteSourceCode();
		if (marketMap.get(quoteSource) == null) {
			MT5API mt5API = new MT5API(mt5ConnectInfo.getUser(), mt5ConnectInfo.getPassword(), mt5ConnectInfo.getHost(), mt5ConnectInfo.getPort());
			try {
				mt5API.Connect();
				marketMap.put(quoteSource, mt5API);
			} catch (ConnectException e) {
				log.error("初始化 MT5 API 异常 Exception: ", e);
			}
			infoMap.put(quoteSource, mt5ConnectInfo);
		}
		return marketMap.get(quoteSource);
	}

	/**
	 * 重新初始化 MT5 API
	 * 只能建立一个链接
	 * @return
	 */
	public static MT5API getReInstanceApi(Mt5ConnectInfo mt5ConnectInfo) {
		String quoteSource = mt5ConnectInfo.getQuoteSourceCode();
		MT5API instanceApi = null;
		try {
			marketMap.get(quoteSource).Disconnect();
			marketMap.remove(quoteSource);
			instanceApi = getInstanceApi(mt5ConnectInfo);
			marketMap.put(quoteSource, instanceApi);
		} catch (Exception e) {
			log.error("{} 重新初始化 MT5 API 异常 Exception: ", quoteSource, e);
		}
		return instanceApi;
	}

	/**
	 *	项目运行时启动 MT5 价格
	 */
	@Async
	@EventListener(ApplicationReadyEvent.class)
	public void initMt5Price(){
		quoteSourceMarketService.startConnect(null);
	}

}
