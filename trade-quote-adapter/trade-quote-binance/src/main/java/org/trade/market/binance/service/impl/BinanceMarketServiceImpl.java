package org.trade.market.binance.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.binance.connector.client.WebSocketStreamClient;
import com.binance.connector.client.impl.WebSocketStreamClientImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.binance.conf.BinanceConnectInfo;
import org.trade.market.binance.conf.BinanceConnectStart;
import org.trade.market.binance.cron.BinanceReconnectCron;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IQuoteSourceMarketService;
import org.trade.market.service.IMarketService;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 币安行情
 */
@Slf4j
@Service("BinanceMarketServiceImpl")
public class BinanceMarketServiceImpl implements IQuoteSourceMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param quoteSource
	 */
	@Override
	public void startConnect(String quoteSource) {
		BinanceConnectInfo binanceConnectInfo = getQuoteSourceCodeConf(quoteSource);

		List<BinanceConnectInfo> listDs = new ArrayList<>();
		if (binanceConnectInfo == null) {
			Enumeration<String> quoteSourceKeys = StaticCacheInfo.quoteSourceConfigMap.keys();
			while (quoteSourceKeys.hasMoreElements()) {
				String quoteSourceCode = quoteSourceKeys.nextElement();
				BinanceConnectInfo connect = getQuoteSourceCodeConf(quoteSourceCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(binanceConnectInfo);
		}

		for (BinanceConnectInfo connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(connect.getId());

			log.info("---------------------------------------------- 启动 {} Binance 连接 ----------------------------------------------", connect.getQuoteSourceCode());
			WebSocketStreamClient streamClient = new WebSocketStreamClientImpl(connect.getStreamUrl());
			BinanceConnectStart.marketMap.put(connect.getQuoteSourceCode(), streamClient);
			BinanceConnectStart.infoMap.put(connect.getQuoteSourceCode(), connect);

			log.info("---------------------------------------------- 订阅 {} Binance 品种深度 ----------------------------------------------", connect.getQuoteSourceCode());
			subAllSymbol(connect.getQuoteSourceCode());		// 订阅品种深度
		}
	}

	/**
	 * 行情源配置
	 * @param quoteSourceCode
	 * @return
	 */
	private BinanceConnectInfo getQuoteSourceCodeConf(String quoteSourceCode) {
		BinanceConnectInfo connect = null;
		if (quoteSourceCode != null) {
			do {
				if (StaticCacheInfo.quoteSourceConfigMap != null) {
					QuoteSourceEntity quoteSourceEntity = StaticCacheInfo.quoteSourceConfigMap.get(quoteSourceCode);
					if (quoteSourceEntity.getQuoteSourceType() == QuoteSourceType.BINANCE && quoteSourceEntity.getStatus() == UsableStatus.ENABLE) {
						connect = new BinanceConnectInfo();
						connect.setId(quoteSourceEntity.getId());
						connect.setQuoteSourceCode(quoteSourceEntity.getCode());
						connect.setHost("https://api.binance.com");
						if (JSON.isValidObject(quoteSourceEntity.getConfInfo())) {
							String streamUrl = JSON.parseObject(quoteSourceEntity.getConfInfo()).getString("streamUrl");
							if (streamUrl != null && !streamUrl.isBlank()) connect.setStreamUrl(streamUrl);
						}
					}
				}
				try { Thread.sleep(1000); } catch (InterruptedException e) { }
			} while (StaticCacheInfo.quoteSourceConfigMap == null);
		}
		return connect;
	}

	/**
	 * 重新启动连接
	 * @param quoteSource
	 */
	@Override
	public void reConnect(String quoteSource) {
		// 记录连接时间
		BinanceConnectInfo connectInfo = BinanceConnectStart.infoMap.get(quoteSource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		log.info("---------------------------------------------- {} 重新订阅全部连接 ----------------------------------------------", quoteSource);
		subAllSymbol(quoteSource);
	}

	/**
	 * 关闭连接
	 * @param quoteSource
	 */
	@Override
	public void closeConnect(String quoteSource) {
		log.info("---------------------------------------------- 关闭 {} Binance 连接 ----------------------------------------------", quoteSource);
		if (BinanceConnectStart.marketMap.get(quoteSource) != null) {
			for (String key : new ArrayList<>(BinanceConnectStart.connectionMap.keySet())) {
				String prefix = quoteSource + "-";
				if (key.startsWith(prefix)) unsubSymbol(quoteSource, key.substring(prefix.length()));
			}
		}
		// 删除连接信息
		BinanceConnectStart.marketMap.remove(quoteSource);
		BinanceConnectStart.infoMap.remove(quoteSource);
		// 删除该 quoteSource 下所有品种的 syncTime
		String prefix = quoteSource + "-";
		BinanceReconnectCron.syncTimeMap.keySet().removeIf(k -> k.startsWith(prefix));
		BinanceReconnectCron.subscriptionTokens.keySet().removeIf(k -> k.startsWith(prefix));
	}

	/**
	 * 是否连接成功
	 * @param quoteSource
	 * @return
	 */
	@Override
	public Boolean isConnect(String quoteSource) {
		Enumeration<String> keys = BinanceConnectStart.marketMap.keys();
		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			if (key.equals(quoteSource)) return true;
		}
		return false;
	}

	/**
	 * 订阅交易品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String quoteSource, String symbol) {
		String symbolKey = quoteSource + "-" + symbol;
		try {
			WebSocketStreamClient streamClient = BinanceConnectStart.marketMap.get(quoteSource);
			BinanceConnectInfo binanceConnectInfo = BinanceConnectStart.infoMap.get(quoteSource);
			if (streamClient != null) {
				// 先取消订阅
				if (BinanceConnectStart.connectionMap.containsKey(symbolKey))
					unsubSymbol(quoteSource, symbol);
				/** 订阅行情 */
				Object subscriptionToken = new Object();
				BinanceReconnectCron.subscriptionTokens.put(symbolKey, subscriptionToken);
				int connectId = streamClient.partialDepthStream(symbol, binanceConnectInfo.getLevels(), binanceConnectInfo.getSpeed(), response -> {}, ((event) -> {
					try {
						if (BinanceReconnectCron.subscriptionTokens.get(symbolKey) != subscriptionToken) return;
						SymbolDepthDTO depth = formatDepth(event);
						// 按品种粒度更新 syncTime，避免其他品种数据掩盖当前品种的流中断
						BinanceReconnectCron.syncTimeMap.put(symbolKey, System.currentTimeMillis());
						//  验证行情源是否禁用
						if (StaticCacheInfo.quoteSourceEnabledMap.containsKey(quoteSource) && StaticCacheInfo.quoteSourceEnabledMap.get(quoteSource)) {
							Long timestamp = System.currentTimeMillis();
							List<DepthDataDTO> asks = depth.getAsks();
							List<DepthDataDTO> bids = depth.getBids();

							// 发送深度封装到 MQTT
							marketService.sendPriceBook(new SymbolDepthDTO(timestamp, symbolKey, null, null,
								JSON.parseArray(JSON.toJSONString(asks), DepthDataDTO.class),
								JSON.parseArray(JSON.toJSONString(bids), DepthDataDTO.class)));
						}
					} catch (Exception e) {
						log.error("异常 Exception: ", e);
					}
				}), (code, reason) -> BinanceReconnectCron.connectionEnded(symbolKey, subscriptionToken),
					(code, reason) -> BinanceReconnectCron.connectionEnded(symbolKey, subscriptionToken),
					(error, response) -> BinanceReconnectCron.connectionEnded(symbolKey, subscriptionToken));
				BinanceConnectStart.connectionMap.put(symbolKey, connectId);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种深度异常 Exception: {}", quoteSource, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param quoteSource
	 */
	@Override
	public void subAllSymbol(String quoteSource) {
		try {
			WebSocketStreamClient streamClient = BinanceConnectStart.marketMap.get(quoteSource);
			if (streamClient != null) {
				StringBuilder subscribeStr = new StringBuilder();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					String[] split = subKey.split("-");
					if (split.length == 2 && split[0].equals(quoteSource)) {
						String symbol = split[1];
						subSymbol(quoteSource, symbol);	// 订阅交易品种
						subscribeStr.append(symbol).append(", ");
					}
				}
				// TODO 错误的产品订阅失败，不抛出异常, 订阅正常连接只是没有任何数据推送
				log.info("{} 订阅交易品种深度：{}", quoteSource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种深度 Exception: {}", quoteSource, e.getMessage());
		}
	}

	/**
	 * 取消订阅交易品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String quoteSource, String symbol) {
		String symbolKey = quoteSource + "-" + symbol;
		try {
			// 主动退订先撤销标记，关闭旧连接不会触发新一轮重连。
			BinanceReconnectCron.subscriptionTokens.remove(symbolKey);
			BinanceReconnectCron.syncTimeMap.remove(symbolKey);
			Integer connectId = BinanceConnectStart.connectionMap.get(symbolKey);
			if (connectId != null) {
				// 先关闭连接
				BinanceConnectStart.marketMap.get(quoteSource).closeConnection(connectId);
				BinanceConnectStart.connectionMap.remove(symbolKey);
				log.info("{} 取消订阅交易品种深度", symbolKey);
			}
		} catch (Exception e) {
			log.error("{} 重新连接交易品种深度异常 Exception: {}", symbolKey, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param quoteSource
	 */
	@Override
	public void unsubAllSymbol(String quoteSource) {
		try {
			Enumeration<String> keys = BinanceConnectStart.connectionMap.keys();
			while (keys.hasMoreElements()) {
				String[] symbolKey = keys.nextElement().split("-");
				if (symbolKey.length == 2 && symbolKey[0].equals(quoteSource))
					unsubSymbol(symbolKey[0], symbolKey[1]);
			}
		} catch (Exception e) {
			log.error("{} 取消订阅全部品种深度异常 Exception: ", quoteSource, e.getMessage());
		}
	}

	/**
	 * 将市场深度数据转换为 所需要的格式
	 * @param event
	 * @return
	 */
	public static SymbolDepthDTO formatDepth(String event){
		JSONObject depthJSON = JSONObject.parseObject(event);
		// bids
		JSONArray bids = depthJSON.getJSONArray("bids");
		List<DepthDataDTO> bidsList = bids.stream().map(json -> {
			JSONArray jsonAry = JSON.parseArray(json.toString());
			return new DepthDataDTO(jsonAry.getBigDecimal(0), jsonAry.getBigDecimal(1));
		}).collect(Collectors.toList());

		// asks
		JSONArray asks = depthJSON.getJSONArray("asks");
		List<DepthDataDTO> asksList = asks.stream().map(json -> {
			JSONArray jsonAry = JSON.parseArray(json.toString());
			return new DepthDataDTO(jsonAry.getBigDecimal(0), jsonAry.getBigDecimal(1));
		}).collect(Collectors.toList());

		return new SymbolDepthDTO(null, null, null, null, asksList, bidsList);
	}
}
