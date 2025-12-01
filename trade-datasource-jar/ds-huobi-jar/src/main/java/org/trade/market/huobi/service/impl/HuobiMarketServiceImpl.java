package org.trade.market.huobi.service.impl;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.huobi.conf.HuobiConnectInfo;
import org.trade.market.huobi.conf.HuobiConnectStart;
import org.trade.market.huobi.cron.HuobiReconnectCron;
import org.trade.market.huobi.huobi.client.MarketClient;
import org.trade.market.huobi.huobi.client.req.market.SubMarketDepthRequest;
import org.trade.market.huobi.huobi.constant.HuobiOptions;
import org.trade.market.huobi.huobi.enums.DepthStepEnum;
import org.trade.market.huobi.huobi.huobi.connection.HuobiWebSocketConnection;
import org.trade.market.huobi.huobi.model.market.MarketDepth;
import org.trade.market.huobi.huobi.model.market.PriceLevel;
import org.trade.market.service.IDsMarketService;
import org.trade.market.service.IMarketService;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;

import java.util.*;

/**
 * 火币行情
 */
@Slf4j
@Service("HuobiMarketServiceImpl")
public class HuobiMarketServiceImpl implements IDsMarketService {

	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param datasource
	 */
	@Override
	public void startConnect(String datasource) {
		HuobiConnectInfo huobiConnectInfo = getDatasourceConf(datasource);

		List<HuobiConnectInfo> listDs = new ArrayList<>();
		if (huobiConnectInfo == null) {
			Enumeration<String> dsKeys = StaticCacheInfo.dsConfMap.keys();
			while (dsKeys.hasMoreElements()) {
				String dsCode = dsKeys.nextElement();
				HuobiConnectInfo connect = getDatasourceConf(dsCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(huobiConnectInfo);
		}

		for (HuobiConnectInfo connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(connect.getId());

			log.info("---------------------------------------------- 启动 {} Huobi 连接 ----------------------------------------------", connect.getDatasource());
			MarketClient marketClient = MarketClient.create(new HuobiOptions());
			HuobiConnectStart.marketMap.put(connect.getDatasource(), marketClient);
			HuobiConnectStart.infoMap.put(connect.getDatasource(), connect);

			log.info("---------------------------------------------- 订阅 {} Huobi 品种深度 ----------------------------------------------", connect.getDatasource());
			subAllSymbol(connect.getDatasource());		// 订阅品种深度
		}
	}

	/**
	 * 行情数据源配置
	 * @param dsCode
	 * @return
	 */
	private HuobiConnectInfo getDatasourceConf(String dsCode) {
		HuobiConnectInfo connect = null;
		if (dsCode != null) {
			do {
				if (StaticCacheInfo.dsConfMap != null) {
					DatasourceEntity datasourceEntity = StaticCacheInfo.dsConfMap.get(dsCode);
					if (datasourceEntity.getDsType() == MarketDsEnum.HUOBI && datasourceEntity.getStatus() == UsableStatus.ENABLE) {
						connect = new HuobiConnectInfo();
						connect.setId(datasourceEntity.getId());
						connect.setDatasource(datasourceEntity.getCode());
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
		HuobiConnectInfo connectInfo = HuobiConnectStart.infoMap.get(datasource);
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
		log.info("---------------------------------------------- 关闭 {} Huobi 连接 ----------------------------------------------", datasource);
		if (HuobiConnectStart.marketMap.get(datasource) != null) {
			// 关闭所有订阅
			Set<Map.Entry<String, MarketClient>> entries = HuobiConnectStart.marketMap.entrySet();
			for (Map.Entry<String, MarketClient> entrie : entries) {
				String key = entrie.getKey();
				try {
					String[] split = key.split("-");
					if (split.length == 2 && split[0].equals(datasource)) {
						HuobiConnectStart.connectionMap.get(key).close();
						HuobiConnectStart.connectionMap.remove(key);
					}
				} catch (Exception e) {
					log.error("{} 关闭连接异常：", key, e.getMessage());
				}
			}
		}
		// 删除连接信息
		HuobiConnectStart.marketMap.remove(datasource);
		HuobiConnectStart.infoMap.remove(datasource);
		HuobiReconnectCron.syncTimeMap.remove(datasource);
	}

	/**
	 * 是否连接成功
	 * @param datasource
	 * @return
	 */
	@Override
	public Boolean isConnect(String datasource) {
		Enumeration<String> keys = HuobiConnectStart.marketMap.keys();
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
			MarketClient marketClient = HuobiConnectStart.marketMap.get(datasource);
			if (marketClient != null) {
				// 先取消订阅
				if (HuobiConnectStart.connectionMap.containsKey(symbolKey))
					unsubSymbol(datasource, symbol);
				/** 订阅行情 */
				HuobiWebSocketConnection huobiWebSocketConnection = marketClient.subMarketDepth(SubMarketDepthRequest.builder().symbol(symbol).step(DepthStepEnum.STEP0).build(), (marketDetailEvent) -> {
					try {
						MarketDepth depth = marketDetailEvent.getDepth();
						HuobiReconnectCron.syncTimeMap.put(datasource, System.currentTimeMillis());
						// 验证数据源是否禁用
						if (StaticCacheInfo.dsOnOffMap.containsKey(datasource) && StaticCacheInfo.dsOnOffMap.get(datasource)) {
							Long timestamp = depth.getTs();
							List<PriceLevel> asks = depth.getAsks();
							List<PriceLevel> bids = depth.getBids();

							// 发送深度封装到 MQTT
							marketService.sendPriceBook(new SymbolDepthDTO(timestamp, symbolKey, null, null,
								JSON.parseArray(JSON.toJSONString(asks), DepthDataDTO.class),
								JSON.parseArray(JSON.toJSONString(bids), DepthDataDTO.class)));
						}
					} catch (Exception e) {
						log.error("异常 Exception: ", e);
					}
				});
				HuobiConnectStart.connectionMap.put(symbolKey, huobiWebSocketConnection);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种深度异常 Exception: {}", symbolKey, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param datasource
	 */
	@Override
	public void subAllSymbol(String datasource) {
		try {
			MarketClient marketClient = HuobiConnectStart.marketMap.get(datasource);
			if (marketClient != null) {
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
//				subSymbol("huobi", "btcusdt");
				// TODO 错误的产品订阅失败，不抛出异常打印连接订阅失败，每隔15秒重新订阅
				log.info("{} 订阅交易品种深度：{}", datasource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种深度异常 Exception: {}", datasource, e.getMessage());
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
			HuobiWebSocketConnection huobiWebSocketConnection = HuobiConnectStart.connectionMap.get(symbolKey);
			if (huobiWebSocketConnection != null) {
				// 先关闭连接
				huobiWebSocketConnection.close();
				HuobiConnectStart.connectionMap.remove(symbolKey);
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
			Enumeration<String> keys = HuobiConnectStart.connectionMap.keys();
			while (keys.hasMoreElements()) {
				String[] symbolKey = keys.nextElement().split("-");
				if (symbolKey.length == 2 && symbolKey[0].equals(datasource))
					unsubSymbol(symbolKey[0], symbolKey[1]);
			}
		} catch (Exception e) {
			log.error("{} 取消订阅全部品种深度异常 Exception: ", datasource, e.getMessage());
		}
	}
}
