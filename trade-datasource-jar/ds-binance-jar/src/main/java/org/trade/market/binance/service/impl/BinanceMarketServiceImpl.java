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
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IDsMarketService;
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
public class BinanceMarketServiceImpl implements IDsMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param datasource
	 */
	@Override
	public void startConnect(String datasource) {
		BinanceConnectInfo binanceConnectInfo = getDatasourceConf(datasource);

		List<BinanceConnectInfo> listDs = new ArrayList<>();
		if (binanceConnectInfo == null) {
			Enumeration<String> dsKeys = StaticCacheInfo.dsConfMap.keys();
			while (dsKeys.hasMoreElements()) {
				String dsCode = dsKeys.nextElement();
				BinanceConnectInfo connect = getDatasourceConf(dsCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(binanceConnectInfo);
		}

		for (BinanceConnectInfo connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(connect.getId());

			log.info("---------------------------------------------- 启动 {} Binance 连接 ----------------------------------------------", connect.getDatasource());
			WebSocketStreamClient streamClient = new WebSocketStreamClientImpl(connect.getStreamUrl());
			BinanceConnectStart.marketMap.put(connect.getDatasource(), streamClient);
			BinanceConnectStart.infoMap.put(connect.getDatasource(), connect);

			log.info("---------------------------------------------- 订阅 {} Binance 品种深度 ----------------------------------------------", connect.getDatasource());
			subAllSymbol(connect.getDatasource());		// 订阅品种深度
		}
	}

	/**
	 * 行情数据源配置
	 * @param dsCode
	 * @return
	 */
	private BinanceConnectInfo getDatasourceConf(String dsCode) {
		BinanceConnectInfo connect = null;
		if (dsCode != null) {
			do {
				if (StaticCacheInfo.dsConfMap != null) {
					DatasourceEntity datasourceEntity = StaticCacheInfo.dsConfMap.get(dsCode);
					if (datasourceEntity.getDsType() == MarketDsEnum.BINANCE && datasourceEntity.getStatus() == UsableStatus.ENABLE) {
						connect = new BinanceConnectInfo();
						connect.setId(datasourceEntity.getId());
						connect.setDatasource(datasourceEntity.getCode());
						connect.setHost("https://api.binance.com");
						if (JSON.isValidObject(datasourceEntity.getConfInfo())) {
							String streamUrl = JSON.parseObject(datasourceEntity.getConfInfo()).getString("streamUrl");
							if (streamUrl != null && !streamUrl.isBlank()) connect.setStreamUrl(streamUrl);
						}
					}
				}
				try { Thread.sleep(1000); } catch (InterruptedException e) { }
			} while (StaticCacheInfo.dsConfMap == null);
		}
		return connect;
	}

	/**
	 * 重新启动连接
	 * @param datasource
	 */
	@Override
	public void reConnect(String datasource) {
		// 记录连接时间
		BinanceConnectInfo connectInfo = BinanceConnectStart.infoMap.get(datasource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		log.info("---------------------------------------------- {} 重新订阅全部连接 ----------------------------------------------", datasource);
		subAllSymbol(datasource);
	}

	/**
	 * 关闭连接
	 * @param datasource
	 */
	@Override
	public void closeConnect(String datasource) {
		log.info("---------------------------------------------- 关闭 {} Binance 连接 ----------------------------------------------", datasource);
		if (BinanceConnectStart.marketMap.get(datasource) != null) {
			for (String key : new ArrayList<>(BinanceConnectStart.connectionMap.keySet())) {
				String prefix = datasource + "-";
				if (key.startsWith(prefix)) unsubSymbol(datasource, key.substring(prefix.length()));
			}
		}
		// 删除连接信息
		BinanceConnectStart.marketMap.remove(datasource);
		BinanceConnectStart.infoMap.remove(datasource);
		// 删除该 datasource 下所有品种的 syncTime
		String prefix = datasource + "-";
		BinanceReconnectCron.syncTimeMap.keySet().removeIf(k -> k.startsWith(prefix));
		BinanceReconnectCron.subscriptionTokens.keySet().removeIf(k -> k.startsWith(prefix));
	}

	/**
	 * 是否连接成功
	 * @param datasource
	 * @return
	 */
	@Override
	public Boolean isConnect(String datasource) {
		Enumeration<String> keys = BinanceConnectStart.marketMap.keys();
		while (keys.hasMoreElements()) {
			String key = keys.nextElement();
			if (key.equals(datasource)) return true;
		}
		return false;
	}

	/**
	 * 订阅交易品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String datasource, String symbol) {
		String symbolKey = datasource + "-" + symbol;
		try {
			WebSocketStreamClient streamClient = BinanceConnectStart.marketMap.get(datasource);
			BinanceConnectInfo binanceConnectInfo = BinanceConnectStart.infoMap.get(datasource);
			if (streamClient != null) {
				// 先取消订阅
				if (BinanceConnectStart.connectionMap.containsKey(symbolKey))
					unsubSymbol(datasource, symbol);
				/** 订阅行情 */
				Object subscriptionToken = new Object();
				BinanceReconnectCron.subscriptionTokens.put(symbolKey, subscriptionToken);
				int connectId = streamClient.partialDepthStream(symbol, binanceConnectInfo.getLevels(), binanceConnectInfo.getSpeed(), response -> {}, ((event) -> {
					try {
						if (BinanceReconnectCron.subscriptionTokens.get(symbolKey) != subscriptionToken) return;
						SymbolDepthDTO depth = formatDepth(event);
						// 按品种粒度更新 syncTime，避免其他品种数据掩盖当前品种的流中断
						BinanceReconnectCron.syncTimeMap.put(symbolKey, System.currentTimeMillis());
						//  验证数据源是否禁用
						if (StaticCacheInfo.dsOnOffMap.containsKey(datasource) && StaticCacheInfo.dsOnOffMap.get(datasource)) {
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
			log.error("{} 订阅交易品种深度异常 Exception: {}", datasource, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param datasource
	 */
	@Override
	public void subAllSymbol(String datasource) {
		try {
			WebSocketStreamClient streamClient = BinanceConnectStart.marketMap.get(datasource);
			if (streamClient != null) {
				StringBuilder subscribeStr = new StringBuilder();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					String[] split = subKey.split("-");
					if (split.length == 2 && split[0].equals(datasource)) {
						String symbol = split[1];
						subSymbol(datasource, symbol);	// 订阅交易品种
						subscribeStr.append(symbol).append(", ");
					}
				}
				// TODO 错误的产品订阅失败，不抛出异常, 订阅正常连接只是没有任何数据推送
				log.info("{} 订阅交易品种深度：{}", datasource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种深度 Exception: {}", datasource, e.getMessage());
		}
	}

	/**
	 * 取消订阅交易品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String datasource, String symbol) {
		String symbolKey = datasource + "-" + symbol;
		try {
			// 主动退订先撤销标记，关闭旧连接不会触发新一轮重连。
			BinanceReconnectCron.subscriptionTokens.remove(symbolKey);
			BinanceReconnectCron.syncTimeMap.remove(symbolKey);
			Integer connectId = BinanceConnectStart.connectionMap.get(symbolKey);
			if (connectId != null) {
				// 先关闭连接
				BinanceConnectStart.marketMap.get(datasource).closeConnection(connectId);
				BinanceConnectStart.connectionMap.remove(symbolKey);
				log.info("{} 取消订阅交易品种深度", symbolKey);
			}
		} catch (Exception e) {
			log.error("{} 重新连接交易品种深度异常 Exception: {}", symbolKey, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param datasource
	 */
	@Override
	public void unsubAllSymbol(String datasource) {
		try {
			Enumeration<String> keys = BinanceConnectStart.connectionMap.keys();
			while (keys.hasMoreElements()) {
				String[] symbolKey = keys.nextElement().split("-");
				if (symbolKey.length == 2 && symbolKey[0].equals(datasource))
					unsubSymbol(symbolKey[0], symbolKey[1]);
			}
		} catch (Exception e) {
			log.error("{} 取消订阅全部品种深度异常 Exception: ", datasource, e.getMessage());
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
