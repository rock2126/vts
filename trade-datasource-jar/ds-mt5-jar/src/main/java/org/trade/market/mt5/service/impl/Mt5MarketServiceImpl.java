package org.trade.market.mt5.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.mt5.conf.Mt5ConnectInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.cron.Mt5ReconnectCron;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.mt5.mt5.OnQuote;
import org.trade.market.mt5.mt5.Quote;
import org.trade.market.service.IDsMarketService;
import org.trade.market.service.IMarketService;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.*;

/**
 * MT5行情
 */
@Slf4j
@Service("Mt5MarketServiceImpl")
public class Mt5MarketServiceImpl implements IDsMarketService {
	@org.springframework.beans.factory.annotation.Value("${market.kline.mt5-history.datasource:}")
	private String historyDatasource;
	@org.springframework.beans.factory.annotation.Value("${market.kline.mt5-history.timestamp-zone:}")
	private String historyTimestampZone;


	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param datasource
	 */
	@Override
	public void startConnect(String datasource) {
		Mt5ConnectInfo mt5ConnectInfo = getDatasourceConf(datasource);

		List<Mt5ConnectInfo> listDs = new ArrayList<>();
		if (mt5ConnectInfo == null) {
			Enumeration<String> dsKeys = StaticCacheInfo.dsConfMap.keys();
			while (dsKeys.hasMoreElements()) {
				String dsCode = dsKeys.nextElement();
				Mt5ConnectInfo connect = getDatasourceConf(dsCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(mt5ConnectInfo);
		}

		for (Mt5ConnectInfo mt5Connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(mt5Connect.getId());

			log.info("---------------------------------------------- 启动 {} MT5 价格监听 ----------------------------------------------", mt5Connect.getDatasource());
			Boolean isConnect = startPriceListener(mt5Connect);// 启动价格监听
			if (isConnect) {
				log.info("---------------------------------------------- 订阅 {} MT5 品种价格 ----------------------------------------------", mt5Connect.getDatasource());
				subAllSymbol(mt5Connect.getDatasource());		// 订阅品种价格
			}
		}
	}

	/**
	 * 行情数据源配置
	 * @param dsCode
	 * @return
	 */
	private Mt5ConnectInfo getDatasourceConf(String dsCode) {
		Mt5ConnectInfo connect = null;
		if (dsCode != null) {
			do {
				if (StaticCacheInfo.dsConfMap != null) {
					DatasourceEntity datasourceEntity = StaticCacheInfo.dsConfMap.get(dsCode);
					if (datasourceEntity.getDsType() == MarketDsEnum.MT5 && datasourceEntity.getStatus() == UsableStatus.ENABLE) {
						String confInfo = datasourceEntity.getConfInfo();
						if (JSON.isValidObject(confInfo)) {
							JSONObject jsonConf = JSON.parseObject(confInfo);
							connect = new Mt5ConnectInfo();
							connect.setId(datasourceEntity.getId());
							connect.setDatasource(datasourceEntity.getCode());
							connect.setHost(jsonConf.getString("host"));
							connect.setPort(jsonConf.getInteger("port"));
							connect.setUser(jsonConf.getLong("login"));
							connect.setPassword(jsonConf.getString("password"));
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
		Mt5ConnectInfo connectInfo = Mt5ConnectStart.infoMap.get(datasource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		log.info("---------------------------------------------- {} 重新启动连接 ----------------------------------------------", datasource);
		Mt5ConnectInfo mt5ConnectInfo = Mt5ConnectStart.infoMap.get(datasource);
		MT5API api = Mt5ConnectStart.getInstanceApi(mt5ConnectInfo);
		if (api != null)
			if (api.Connected()) api.Disconnect();
		api = Mt5ConnectStart.getReInstanceApi(mt5ConnectInfo);
		if (api != null) startConnect(mt5ConnectInfo.getDatasource());
	}

	/**
	 * 关闭连接
	 * @param datasource
	 */
	@Override
	public void closeConnect(String datasource) {
		log.info("---------------------------------------------- 关闭 {} MT5 连接 ----------------------------------------------", datasource);
		if (Mt5ConnectStart.marketMap.get(datasource) != null) Mt5ConnectStart.marketMap.get(datasource).Disconnect();		// 断开连接
		// 删除连接信息
		Mt5ConnectStart.marketMap.remove(datasource);
		Mt5ConnectStart.infoMap.remove(datasource);
		Mt5ReconnectCron.syncTimeMap.remove(datasource);
		StaticCacheInfo.dsSymbolListMap.remove(datasource);
	}

	/**
	 * 是否连接成功
	 * @param datasource
	 * @return
	 */
	@Override
	public Boolean isConnect(String datasource) {
		MT5API mt5API = Mt5ConnectStart.marketMap.get(datasource);
		if (mt5API != null) return mt5API.Connected();

		return false;
	}

	/**
	 * 订阅交易品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String datasource, String symbol) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(datasource);
			if (mt5API != null) {
				mt5API.Subscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种异常 Exception: {}", datasource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param datasource
	 */
	@Override
	public void subAllSymbol(String datasource) {
		subAll(datasource, true);
	}

	/**
	 * 取消订阅品种
	 * @param datasource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String datasource, String symbol) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(datasource);
			if (mt5API != null) {
				mt5API.Unsubscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 交易品种重新订阅异常 Exception: {}", datasource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param datasource
	 */
	@Override
	public void unsubAllSymbol(String datasource) {
		subAll(datasource, false);
	}

	/**
	 * 订阅全部品种
	 * @param datasource
	 * @param isSubscribe
	 */
	private void subAll(String datasource, Boolean isSubscribe) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(datasource);
			if (mt5API != null) {
				StringBuilder subscribeStr = new StringBuilder();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					try {
						String prefix = datasource + "-";
						if (subKey.startsWith(prefix)) {
							String symbol = subKey.substring(prefix.length());
							if (isSubscribe) mt5API.Subscribe(symbol);	// 订阅交易品种
							else mt5API.Unsubscribe(symbol);	// 取消订阅交易品种
							subscribeStr.append(symbol).append(", ");
						}
						// TODO 错误的产品订阅失败，抛出异常 Symbol not found: ABCD
					} catch (Exception e) {
						log.error("{} 订阅交易品种异常 Exception: {}", subKey, e.getMessage());
					}
				}
				log.info("{} 订阅交易品种：{}", datasource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种异常 Exception: {}", datasource, e.getMessage());
		}
	}

	/**
	 * 启动价格监听
	 * @param mt5ConnectInfo
	 * @return
	 */
	public Boolean startPriceListener(Mt5ConnectInfo mt5ConnectInfo) {
		String datasource = mt5ConnectInfo.getDatasource();
		try {
			MT5API api = Mt5ConnectStart.getInstanceApi(mt5ConnectInfo);
			if (api != null) {
				// 逐笔回调按接收顺序提交到行情专用执行器，饱和时形成TCP反压。
				api.ProcessEventsIn = org.trade.market.mt5.mt5.ProcessEvents.SingleThread;
				// 完成MT5全量同步后，按本服务器合约目录匹配订阅名，不依赖券商或固定编码。
				if (api.Symbols.Infos != null) {
					List<String> symbols = Arrays.stream(api.Symbols.Infos).map(info -> info.Name).filter(Objects::nonNull).toList();
					marketService.refreshSymbolSubscriptions(datasource, symbols);
				}
				var quoteZone = datasource.equals(historyDatasource) && historyTimestampZone != null && !historyTimestampZone.isBlank()
					? org.trade.market.utils.BrokerZone.resolve(historyTimestampZone) : ZoneOffset.ofHours(8);
				api.OnQuote.addListener(new OnQuote() {
					@Override
					public void invoke(MT5API sender, Quote quote) {
						Mt5ReconnectCron.syncTimeMap.put(datasource, System.currentTimeMillis());
//						log.info("【PriceSync】{}, {}", quote.Symbol, quote.Time);

						// 验证数据源是否禁用
						if (StaticCacheInfo.dsOnOffMap.containsKey(datasource) && StaticCacheInfo.dsOnOffMap.get(datasource)) {
							try {
								// 将时间转换为时间戳, 根据数据源转换时间戳
								long timestamp = quote.Time.atZone(quoteZone).toInstant().toEpochMilli();
								// 将原生MT5报价交给行情服务，按平台品种配置过滤并转发。
								List<DepthDataDTO> asks = new ArrayList<>();
								asks.add(new DepthDataDTO(new BigDecimal(String.valueOf(quote.Ask)), new BigDecimal(String.valueOf(quote.Volume))));
								List<DepthDataDTO> bids = new ArrayList<>();
								bids.add(new DepthDataDTO(new BigDecimal(String.valueOf(quote.Bid)), new BigDecimal(String.valueOf(quote.Volume))));
								marketService.sendPriceBook(new SymbolDepthDTO(timestamp, datasource + "-" + quote.Symbol, quote.Symbol, null, asks, bids));
							} catch (Exception e) {
								log.error("异常 Exception: ", e);
							}
						}
					}
				});
			}
			return api != null;
		} catch (Exception e) {
			log.error("{} 启动价格监听异常 Exception: ", datasource, e);
			return false;
		}
	}
}
