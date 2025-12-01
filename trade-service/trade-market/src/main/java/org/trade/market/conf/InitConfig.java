package org.trade.market.conf;

import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.service.IDatasourceService;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.vo.SymbolNewTickerVO;

import javax.annotation.PostConstruct;
import java.util.Enumeration;
import java.util.List;

/**
 * 初始化配置
 */
@Slf4j
@Configuration
public class InitConfig {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IDatasourceService datasourceService;
	@Autowired
	private ISymbolKlineService symbolKlineService;

	@PostConstruct
	public void init() {
		// 初始化行情源
		datasourceService.clearOrUpdateRedisDatasource();
		// 初始化行情源订阅交易品种行情信息
		datasourceService.clearOrUpdateRedisDsSubSymbol();
	}

	/**
	 * 初始化Ticker
	 * TODO 根据报价统计K线
	 */
	@PostConstruct    // 启动时初始化Ticker
	public void initTicker(){
		do {
			Enumeration<Object> symbols = StaticCacheInfo.tradeSymbolConfMap.keys();
			while (symbols.hasMoreElements()) {
				try {
					String symbol = (String) symbols.nextElement();
					SymbolKlineEntity symbolKlineLast = symbolKlineService.queryLastKline(symbol, KlineTypeEnum.DAY1.getCode());
					// 保存 Ticker 到 Redis
					SymbolNewTickerVO symbolNewTicker = new SymbolNewTickerVO();
					symbolNewTicker.setSymbol(symbol);
					symbolNewTicker.setTime(symbolKlineLast.getKlineTime());
					symbolNewTicker.setOpen(symbolKlineLast.getOpen());
					symbolNewTicker.setHigh(symbolKlineLast.getHigh());
					symbolNewTicker.setLow(symbolKlineLast.getLow());
					symbolNewTicker.setClose(symbolKlineLast.getClose());
					bladeRedis.getHashOps().put(RedisKey.MARKET_NEW_TICKER, symbol, symbolNewTicker);
				} catch (Exception e) {
					log.error("异常 Exception: ", e);
				}
			}
			try { Thread.sleep(3000); } catch (InterruptedException ignored) { }
		} while (StaticCacheInfo.tradeSymbolConfMap.size() > 0);
		log.info("初始化Ticker完成！");
	}

	/**
	 * 初始化所有K线
	 */
	@PostConstruct
	public void initKline() {
		do {
			Enumeration<Object> symbols = StaticCacheInfo.tradeSymbolConfMap.keys();
			while (symbols.hasMoreElements()) {
				try {
					String symbol = (String) symbols.nextElement();
					Thread thread = new Thread(() -> {
						// 按K线类型遍历
						for (KlineTypeEnum klineType : KlineTypeEnum.values()) {
							String redisKey = RedisConfig.KLINE + ":" + symbol + ":" + klineType.getCode();
							try {
								// 清理数据
								bladeRedis.del(redisKey);
								// 添加新数据
								List<String> klineList = symbolKlineService.queryKlineHistory(symbol, klineType.getCode(), System.currentTimeMillis(), 500, null, null);
								for (String klineStr : klineList) {
									// 时间,开,高,低,收
									String[] split = klineStr.split(",");
									bladeRedis.getZSetOps().add(redisKey, klineStr, Double.parseDouble(split[0]));
								}
							} catch (Exception e) {
								log.info("{} 从数据库查询K线并写入缓存异常：{}", redisKey, e.getMessage());
							}
						}
					});
					thread.start();
				} catch (Exception e) {
					log.error("初始化所有K线异常 Exception: ", e);
				}
			}
			try { Thread.sleep(3000); } catch (InterruptedException ignored) { }
		} while (StaticCacheInfo.tradeSymbolConfMap.size() > 0);
	}
}
