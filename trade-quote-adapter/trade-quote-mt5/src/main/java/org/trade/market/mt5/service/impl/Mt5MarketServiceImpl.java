package org.trade.market.mt5.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.mt5.conf.Mt5ConnectInfo;
import org.trade.market.mt5.conf.Mt5ConnectStart;
import org.trade.market.mt5.cron.Mt5ReconnectCron;
import org.trade.market.mt5.mt5.MT5API;
import org.trade.market.mt5.mt5.OnQuote;
import org.trade.market.mt5.mt5.Quote;
import org.trade.market.service.IQuoteSourceMarketService;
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
public class Mt5MarketServiceImpl implements IQuoteSourceMarketService {
	@org.springframework.beans.factory.annotation.Value("${market.kline.mt5-history.quote-source-code:}")
	private String historyQuoteSource;
	@org.springframework.beans.factory.annotation.Value("${market.kline.mt5-history.timestamp-zone:}")
	private String historyTimestampZone;


	@Autowired
	private IMarketService marketService;

	/**
	 * 启动连接
	 * @param quoteSource
	 */
	@Override
	public void startConnect(String quoteSource) {
		Mt5ConnectInfo mt5ConnectInfo = getQuoteSourceCodeConf(quoteSource);

		List<Mt5ConnectInfo> listDs = new ArrayList<>();
		if (mt5ConnectInfo == null) {
			Enumeration<String> quoteSourceKeys = StaticCacheInfo.quoteSourceConfigMap.keys();
			while (quoteSourceKeys.hasMoreElements()) {
				String quoteSourceCode = quoteSourceKeys.nextElement();
				Mt5ConnectInfo connect = getQuoteSourceCodeConf(quoteSourceCode);
				if (connect != null) listDs.add(connect);
			}
		} else {
			listDs.add(mt5ConnectInfo);
		}

		for (Mt5ConnectInfo mt5Connect : listDs) {
			// 记录连接时间
			marketService.saveLastConnectTime(mt5Connect.getId());

			log.info("---------------------------------------------- 启动 {} MT5 价格监听 ----------------------------------------------", mt5Connect.getQuoteSourceCode());
			Boolean isConnect = startPriceListener(mt5Connect);// 启动价格监听
			if (isConnect) {
				log.info("---------------------------------------------- 订阅 {} MT5 品种价格 ----------------------------------------------", mt5Connect.getQuoteSourceCode());
				subAllSymbol(mt5Connect.getQuoteSourceCode());		// 订阅品种价格
			}
		}
	}

	/**
	 * 行情源配置
	 * @param quoteSourceCode
	 * @return
	 */
	private Mt5ConnectInfo getQuoteSourceCodeConf(String quoteSourceCode) {
		Mt5ConnectInfo connect = null;
		if (quoteSourceCode != null) {
			do {
				if (StaticCacheInfo.quoteSourceConfigMap != null) {
					QuoteSourceEntity quoteSourceEntity = StaticCacheInfo.quoteSourceConfigMap.get(quoteSourceCode);
					if (quoteSourceEntity.getQuoteSourceType() == QuoteSourceType.MT5 && quoteSourceEntity.getStatus() == UsableStatus.ENABLE) {
						String confInfo = quoteSourceEntity.getConfInfo();
						if (JSON.isValidObject(confInfo)) {
							JSONObject jsonConf = JSON.parseObject(confInfo);
							connect = new Mt5ConnectInfo();
							connect.setId(quoteSourceEntity.getId());
							connect.setQuoteSourceCode(quoteSourceEntity.getCode());
							connect.setHost(jsonConf.getString("host"));
							connect.setPort(jsonConf.getInteger("port"));
							connect.setUser(jsonConf.getLong("login"));
							connect.setPassword(jsonConf.getString("password"));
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
		Mt5ConnectInfo connectInfo = Mt5ConnectStart.infoMap.get(quoteSource);
		if (connectInfo != null) marketService.saveLastConnectTime(connectInfo.getId());

		log.info("---------------------------------------------- {} 重新启动连接 ----------------------------------------------", quoteSource);
		Mt5ConnectInfo mt5ConnectInfo = Mt5ConnectStart.infoMap.get(quoteSource);
		MT5API api = Mt5ConnectStart.getInstanceApi(mt5ConnectInfo);
		if (api != null)
			if (api.Connected()) api.Disconnect();
		api = Mt5ConnectStart.getReInstanceApi(mt5ConnectInfo);
		if (api != null) startConnect(mt5ConnectInfo.getQuoteSourceCode());
	}

	/**
	 * 关闭连接
	 * @param quoteSource
	 */
	@Override
	public void closeConnect(String quoteSource) {
		log.info("---------------------------------------------- 关闭 {} MT5 连接 ----------------------------------------------", quoteSource);
		if (Mt5ConnectStart.marketMap.get(quoteSource) != null) Mt5ConnectStart.marketMap.get(quoteSource).Disconnect();		// 断开连接
		// 删除连接信息
		Mt5ConnectStart.marketMap.remove(quoteSource);
		Mt5ConnectStart.infoMap.remove(quoteSource);
		Mt5ReconnectCron.syncTimeMap.remove(quoteSource);
		StaticCacheInfo.quoteSourceSymbolsMap.remove(quoteSource);
	}

	/**
	 * 是否连接成功
	 * @param quoteSource
	 * @return
	 */
	@Override
	public Boolean isConnect(String quoteSource) {
		MT5API mt5API = Mt5ConnectStart.marketMap.get(quoteSource);
		if (mt5API != null) return mt5API.Connected();

		return false;
	}

	/**
	 * 订阅交易品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void subSymbol(String quoteSource, String symbol) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(quoteSource);
			if (mt5API != null) {
				mt5API.Subscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 订阅交易品种异常 Exception: {}", quoteSource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 订阅全部交易品种
	 * @param quoteSource
	 */
	@Override
	public void subAllSymbol(String quoteSource) {
		subAll(quoteSource, true);
	}

	/**
	 * 取消订阅品种
	 * @param quoteSource
	 * @param symbol
	 */
	@Override
	public void unsubSymbol(String quoteSource, String symbol) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(quoteSource);
			if (mt5API != null) {
				mt5API.Unsubscribe(symbol);
			}
		} catch (Exception e) {
			log.error("{} 交易品种重新订阅异常 Exception: {}", quoteSource + "-" + symbol, e.getMessage());
		}
	}

	/**
	 * 取消订阅全部品种
	 * @param quoteSource
	 */
	@Override
	public void unsubAllSymbol(String quoteSource) {
		subAll(quoteSource, false);
	}

	/**
	 * 订阅全部品种
	 * @param quoteSource
	 * @param isSubscribe
	 */
	private void subAll(String quoteSource, Boolean isSubscribe) {
		try {
			MT5API mt5API = Mt5ConnectStart.marketMap.get(quoteSource);
			if (mt5API != null) {
				StringBuilder subscribeStr = new StringBuilder();
				// 循环遍历所有品种
				Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
				while (subKeys.hasMoreElements()) {
					String subKey = subKeys.nextElement();
					try {
						String prefix = quoteSource + "-";
						if (subKey.startsWith(prefix)) {
							String symbol = subKey.substring(prefix.length());
							if (isSubscribe) mt5API.Subscribe(symbol);	// 订阅交易品种
							else mt5API.Unsubscribe(symbol);	// 取消订阅交易品种
							subscribeStr.append(symbol).append(", ");
						}
						// NOTE: 错误的品种订阅失败时会抛出 Symbol not found 异常，由下方 catch 隔离并记录日志
					} catch (Exception e) {
						log.error("{} 订阅交易品种异常 Exception: {}", subKey, e.getMessage());
					}
				}
				log.info("{} 订阅交易品种：{}", quoteSource, subscribeStr.toString());
			}
		} catch (Exception e) {
			log.error("{} 订阅全部交易品种异常 Exception: {}", quoteSource, e.getMessage());
		}
	}

	/**
	 * 启动价格监听
	 * @param mt5ConnectInfo
	 * @return
	 */
	public Boolean startPriceListener(Mt5ConnectInfo mt5ConnectInfo) {
		String quoteSource = mt5ConnectInfo.getQuoteSourceCode();
		try {
			MT5API api = Mt5ConnectStart.getInstanceApi(mt5ConnectInfo);
			if (api != null) {
				// 逐笔回调按接收顺序提交到行情专用执行器，饱和时形成TCP反压。
				api.ProcessEventsIn = org.trade.market.mt5.mt5.ProcessEvents.SingleThread;
				// 完成MT5全量同步后，按本服务器合约目录匹配订阅名，不依赖券商或固定编码。
				if (api.Symbols.Infos != null) {
					List<String> symbols = Arrays.stream(api.Symbols.Infos).map(info -> info.Name).filter(Objects::nonNull).toList();
					marketService.refreshSymbolSubscriptions(quoteSource, symbols);
				}
				var quoteZone = quoteSource.equals(historyQuoteSource) && historyTimestampZone != null && !historyTimestampZone.isBlank()
					? org.trade.market.utils.BrokerZone.resolve(historyTimestampZone) : ZoneOffset.ofHours(8);
				api.OnQuote.addListener(new OnQuote() {
					@Override
					public void invoke(MT5API sender, Quote quote) {
						Mt5ReconnectCron.syncTimeMap.put(quoteSource, System.currentTimeMillis());
//						log.info("【PriceSync】{}, {}", quote.Symbol, quote.Time);

						// 验证行情源是否禁用
						if (StaticCacheInfo.quoteSourceEnabledMap.containsKey(quoteSource) && StaticCacheInfo.quoteSourceEnabledMap.get(quoteSource)) {
							try {
								// 将时间转换为时间戳, 根据行情源转换时间戳
								long timestamp = quote.Time.atZone(quoteZone).toInstant().toEpochMilli();
								// 将原生MT5报价交给行情服务，按平台品种配置过滤并转发。
								List<DepthDataDTO> asks = new ArrayList<>();
								asks.add(new DepthDataDTO(new BigDecimal(String.valueOf(quote.Ask)), new BigDecimal(String.valueOf(quote.Volume))));
								List<DepthDataDTO> bids = new ArrayList<>();
								bids.add(new DepthDataDTO(new BigDecimal(String.valueOf(quote.Bid)), new BigDecimal(String.valueOf(quote.Volume))));
								marketService.sendPriceBook(new SymbolDepthDTO(timestamp, quoteSource + "-" + quote.Symbol, quote.Symbol, null, asks, bids));
							} catch (Exception e) {
								log.error("异常 Exception: ", e);
							}
						}
					}
				});
			}
			return api != null;
		} catch (Exception e) {
			log.error("{} 启动价格监听异常 Exception: ", quoteSource, e);
			return false;
		}
	}
}
