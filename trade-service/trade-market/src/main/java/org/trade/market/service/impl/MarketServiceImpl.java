/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.market.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.common.dto.DepthDataDTO;
import org.springblade.common.dto.PriceDataDTO;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.enums.PriceDiscardReasonEnum;
import org.trade.market.job.BatchSavePriceCron;
import org.trade.market.service.IQuoteSourceService;
import org.trade.market.service.IMarketService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.mq.MarketQuotePublisher;
import org.trade.market.util.QuoteDiscardRecovery;
import org.trade.websocket.feign.IPriceSendClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 行情处理服务实现类
 *
 * @author trade
 * @since 2024-05-11
 */
@Slf4j
@Service
public class MarketServiceImpl implements IMarketService {

    @org.springframework.beans.factory.annotation.Value("${market.quotes.required-quote-source:}")
    private String requiredQuoteSource = "";

	public static ThreadPoolExecutor sendMarketThreadPool = new ThreadPoolExecutor(
		5, 10, 100, TimeUnit.SECONDS, new LinkedBlockingQueue<>(10000));

	/** depth 推送节流间隔（毫秒） */
	private static final long DEPTH_THROTTLE_MS = 200L;
	private final ConcurrentHashMap<String, Long> depthLastSentMs = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, Object> priceFilterLocks = new ConcurrentHashMap<>();
	private final QuoteDiscardRecovery discardRecovery = new QuoteDiscardRecovery();

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private MarketQuotePublisher marketQuotePublisher;
	@Autowired
	private IPriceSendClient priceSendClient;
	@Autowired
	private IQuoteSourceService quoteSourceService;

	/**
	 * 发送价格薄
	 * @param symbolDepthDTO
	 */
	@Async("marketQuoteExecutor")
	@Override
	public void sendPriceBook(SymbolDepthDTO symbolDepthDTO) {
		StopWatch priceStopWatch = new StopWatch();
		priceStopWatch.start();

		try {
            if (!requiredQuoteSource.isEmpty() && !java.util.Objects.equals(
                    requiredQuoteSource + "-" + symbolDepthDTO.getSymbol(), symbolDepthDTO.getQuoteSourceCode())) return;
			Long sourceTimestamp = symbolDepthDTO.getTs();	// 原行情源时间
			Long timestamp = System.currentTimeMillis();	// 统一以当前时间为行情源时间
			long quoteTime = requiredQuoteSource.isEmpty() ? timestamp : sourceTimestamp;
			symbolDepthDTO.setTs(quoteTime);
			String quoteSourceKey = symbolDepthDTO.getQuoteSourceCode();

			if (symbolDepthDTO != null && symbolDepthDTO.getBids().size() > 0 && symbolDepthDTO.getAsks().size() > 0) {
				BigDecimal firstBid = symbolDepthDTO.getBids().get(0).getPrice();
				BigDecimal firstBidSize = symbolDepthDTO.getBids().get(0).getAmount();
				BigDecimal firstAsk = symbolDepthDTO.getAsks().get(0).getPrice();
				BigDecimal firstAskSize = symbolDepthDTO.getAsks().get(0).getAmount();
				if (firstBid.compareTo(BigDecimal.ZERO) > 0 && firstAsk.compareTo(BigDecimal.ZERO) > 0) {
					// 发送源数据报价至RabbitMQ 买一卖一发生变化推送
					String newPrice = firstBid + "," + symbolDepthDTO.getBids().get(0).getAmount() + "," + firstAsk + "," + symbolDepthDTO.getAsks().get(0).getAmount();
					boolean lastVary = !(StaticCacheInfo.latestQuoteSourcePriceMap.get(quoteSourceKey) != null && StaticCacheInfo.latestQuoteSourcePriceMap.get(quoteSourceKey).equals(newPrice));
					// 发送源数据报价至WS (已改用RabbitMQ通道，Feign调用注释掉)
					// if (lastVary) sendPriceFeign(timestamp, quoteSourceKey,
					// 		firstBid, symbolDepthDTO.getBids().get(0).getAmount(), firstAsk, symbolDepthDTO.getAsks().get(0).getAmount(), lastVary, null, null);
					// 发送源数据深度至WS
					// sendDepthFeign(timestamp, quoteSourceKey, symbolDepthDTO.getBids(), symbolDepthDTO.getAsks(), null, null);

					String priceBook = JSON.toJSONString(symbolDepthDTO);
					// 将行情分发给订阅的交易品种, 加点差后发送至RabbitMQ
					List<String> subscribeSymbolList = StaticCacheInfo.subscribeSymbolMap.get(quoteSourceKey);
					if (subscribeSymbolList != null && subscribeSymbolList.size() > 0) {
						for (String symbol : subscribeSymbolList) {
							// 判断交易品种是否是交易时间或假期
							if (StaticCacheInfo.priceTimeOnOffMap.containsKey(symbol) && StaticCacheInfo.priceTimeOnOffMap.get(symbol)) {
								// 获取并解析交易品种信息
								Object symbolInfo = StaticCacheInfo.tradeSymbolConfMap.get(symbol);
								if (symbolInfo != null && JSON.isValidObject(symbolInfo.toString())) {
									JSONObject symbolInfoJson = JSON.parseObject(symbolInfo.toString());
									BigDecimal quotationDelay = symbolInfoJson.getBigDecimal("quotationDelay");// 最高报价延迟
									BigDecimal symbolDecimal = symbolInfoJson.getBigDecimal("symbolDecimal");	// 交易品种小数位
									String quotationConf = symbolInfoJson.getString("quotationConf"); // 报价过滤配置

									// 报价信息分发，判断报价延迟，切换行情源
									String[] split = quoteSourceKey.split("-", 2);
									String actualSymbol = symbolDepthDTO.getSymbol();
									boolean exactSource = actualSymbol != null && quoteSourceKey.endsWith("-" + actualSymbol);
									// MT5携带完整合约名，行情源编码或合约后缀含连字符时也能正确拆分。
									String quoteSource = exactSource ? quoteSourceKey.substring(0, quoteSourceKey.length() - actualSymbol.length() - 1) : split[0];
									String quoteSourceSymbol = exactSource ? actualSymbol : split[1];
									Integer sort = StaticCacheInfo.quoteSourcePriorityMap.get(quoteSource);
									if (sort != null) {
										Integer symbolSort = StaticCacheInfo.symbolQuoteSourcePriorityMap.get(symbol);
										if (symbolSort == null || sort <= symbolSort) {
											// 更新当前品种行情源排序
											if (symbolSort == null || sort < symbolSort) StaticCacheInfo.symbolQuoteSourcePriorityMap.put(symbol, sort);
											// 更新当前品种行情同步时间
											StaticCacheInfo.lastSymbolTimeMap.put(symbol, System.currentTimeMillis());

											// 报价过滤
											PriceDiscardReasonEnum priceDiscardReason = priceFilter(symbol, quoteSource, timestamp, firstAsk, firstBid, quotationConf, symbolDecimal);
											if (priceDiscardReason != PriceDiscardReasonEnum.NORMAL) {
												savePrice(symbol, quoteTime, firstBid, firstAsk, quoteSource, quoteSourceSymbol, sourceTimestamp, priceDiscardReason);
												return;
											}

											// 通过过滤后才记录去重基准，保证连续丢弃后获准的相同报价仍能更新缓存和推送。
											StaticCacheInfo.latestQuoteSourcePriceMap.put(quoteSourceKey, newPrice);

											// 存储行情报价到数据库， 重复行情不存储
											if (lastVary) {
												// Redis 保存未加点报价数据
												SymbolPriceDTO symbolPriceDTO = new SymbolPriceDTO(quoteSource, symbol, null, new PriceDataDTO(quoteTime, firstAsk, firstAskSize, firstBid, firstBidSize));
												bladeRedis.getHashOps().put(RedisKey.MARKET_LATEST_PRICE, symbol, JSON.toJSONString(symbolPriceDTO));
												// Redis 保存未加点深度数据
												bladeRedis.getHashOps().put(RedisKey.MARKET_LATEST_DEPTH, symbol, priceBook);

												// 插入价格到JSON 500毫秒内相同的价格不存储
												String newSavePrice = firstBid + "," + firstAsk;
												boolean isSavePrice = !StaticCacheInfo.lastSymbolSaveMap.containsKey(symbol) || isSavePrice(symbol, timestamp, newSavePrice);
												if (isSavePrice) {
													savePrice(symbol, quoteTime, firstBid, firstAsk, quoteSource, quoteSourceSymbol, sourceTimestamp, PriceDiscardReasonEnum.NORMAL);
													// 存储1分钟价格到redis, 用于统计1分钟K线
													bladeRedis.getListOps().rightPush(RedisKey.MARKET_PRICE_1MIN + ":" + symbol + ":" + KlineUtil.convertKlineTypeTime(quoteTime, KlineTypeEnum.MIN1.getCode()), quoteTime + "|" + firstBid.toPlainString());
													Object[] savePrice = {timestamp, newSavePrice};
													StaticCacheInfo.lastSymbolSaveMap.put(symbol, savePrice);
												}
											}

											// 获取交易品种所有账户组并解析
											JSONArray accountGroupIds = symbolInfoJson.getJSONArray("accountGroupIds");
											for (int i = 0; i < accountGroupIds.size(); i++) {
												Long groupId = accountGroupIds.getLong(i);
												Object accountGroupConf = StaticCacheInfo.tradeAccountGroupConfMap.get(symbol + "-" + groupId);
												if (accountGroupConf != null && JSON.isValidObject(accountGroupConf.toString())) {
													JSONObject accountGroupConfJson = JSON.parseObject(accountGroupConf.toString());
													priceBookSpread(accountGroupConfJson.getString("spreadConf"), priceBook, symbolDecimal, lastVary, symbol, groupId);
												}
											}
										}
									} else {
										log.error("{} 获取行情源信息失败！", quoteSource);
									}
								}
							}
						}
					}
				} else {
					log.error("报价错误：{}", JSON.toJSONString(symbolDepthDTO));
				}
			}
		} catch (Exception e) {
			log.error("{} 价格加点差转发处理异常：", JSON.toJSONString(symbolDepthDTO), e);
		}
		priceStopWatch.stop();
		if (priceStopWatch.getTotalTimeMillis() > 100) log.warn("价格加点差转发处理耗时：{} 秒", priceStopWatch.getTotalTimeSeconds());
	}

	/**
	 * 保存价格
	 * @param symbol
	 * @param timestamp
	 * @param firstBid
	 * @param firstAsk
	 * @param quoteSource
	 * @param quoteSourceSymbol
	 * @param sourceTimestamp
	 * @param priceDiscardReason
	 */
	private static void savePrice(String symbol, Long timestamp, BigDecimal firstBid, BigDecimal firstAsk, String quoteSource, String quoteSourceSymbol, Long sourceTimestamp, PriceDiscardReasonEnum priceDiscardReason) {
		// 记录丢弃价格
		StringBuilder dataSb = new StringBuilder();
		dataSb.append("\"").append(timestamp).append(",").append(firstBid.stripTrailingZeros().toPlainString()).append(",")
			.append(firstAsk.stripTrailingZeros().toPlainString()).append(",").append(quoteSource).append(",").append(quoteSourceSymbol).append(",").append(sourceTimestamp)
			.append(",").append(priceDiscardReason.name()).append("\"");
		String dataInfo = dataSb.toString();
		BatchSavePriceCron.addPriceMap(symbol, timestamp, dataInfo);
	}

	@Override
	public void refreshSymbolSubscriptions(String quoteSource, List<String> symbols) {
		StaticCacheInfo.quoteSourceSymbolsMap.put(quoteSource, List.copyOf(symbols));
		quoteSourceService.refreshQuoteSourceSubscriptions();
		log.info("MT5合约目录已更新，quoteSource={}, symbols={}", quoteSource, symbols.size());
	}

	/**
	 * 保存最后连接时间
	 * @param quoteSourceId
	 */
	@Override
	public void saveLastConnectTime(Long quoteSourceId) {
		QuoteSourceEntity quoteSource = new QuoteSourceEntity();
		quoteSource.setId(quoteSourceId);
		quoteSource.setLastConnectTime(new Date());
		quoteSourceService.updateById(quoteSource);
	}

	/**
	 * 500毫秒内相同的价格不存储
	 * @param symbol
	 * @param timestamp
	 * @param newSavePrice
	 * @return
	 */
	private boolean isSavePrice(String symbol, long timestamp, String newSavePrice) {
		try {
			Object[] lastPriceSave = StaticCacheInfo.lastSymbolSaveMap.get(symbol);
			long lastTimestamp = (long) lastPriceSave[0];
			String lastPrice = (String) lastPriceSave[1];
			if ((timestamp-lastTimestamp) >= 500 || !lastPrice.equals(newSavePrice)) return true;
			else return false;
		} catch (Exception e) { log.error("异常：", e); }
		return true;
	}

	/**
	 * 报价过滤：将买价变化量除以平台价格最小单位，换算为配置中的点数。
	 * 比较基准是上一次通过全部过滤的买价，不是上一条收到但可能被丢弃的买价。
	 * 同一品种串行更新过滤状态，避免并发报价合并确认次数或覆盖恢复基准。
	 * @param symbol 平台品种标识
	 * @param source 当前报价的行情源标识
	 * @param timestamp 本服务接收报价的毫秒时间，用于连续性确认
	 * @param firstAsk 当前卖一价
	 * @param firstBid 当前买一价
	 * @param quotationConf 品种报价过滤配置，阈值单位为点
	 * @param symbolDecimal 平台价格最小单位，例如黄金当前为0.001美元
	 * @return 正常放行、丢弃、点差异常或普通过滤状态
	 */
	private PriceDiscardReasonEnum priceFilter(String symbol, String source, long timestamp, BigDecimal firstAsk, BigDecimal firstBid, String quotationConf, BigDecimal symbolDecimal) {
		synchronized (priceFilterLocks.computeIfAbsent(symbol, ignored -> new Object())) {
			return filterPriceLocked(symbol, source, timestamp, firstAsk, firstBid, quotationConf, symbolDecimal);
		}
	}

	private PriceDiscardReasonEnum filterPriceLocked(String symbol, String source, long timestamp, BigDecimal firstAsk, BigDecimal firstBid, String quotationConf, BigDecimal symbolDecimal) {
		try {
			if (quotationConf != null && JSON.isValidObject(quotationConf)) {
				JSONObject confJson = JSONObject.parseObject(quotationConf);
				BigDecimal lastSymbolBid = StaticCacheInfo.filterLastSymbolBidMap.get(symbol);
				BigDecimal difference = null;
				if (lastSymbolBid != null) difference = lastSymbolBid.subtract(firstBid).divide(symbolDecimal, 8, RoundingMode.DOWN);
				// 1、先校验点差；不符合配置的报价不能参与丢弃恢复确认。
				try {
					if (confJson.containsKey("minSpread") && confJson.get("minSpread") != null
						&& confJson.containsKey("maxSpread") && confJson.get("maxSpread") != null) {
						BigDecimal minSpread = confJson.getBigDecimal("minSpread");
						BigDecimal maxSpread = confJson.getBigDecimal("maxSpread");
						BigDecimal spread = firstAsk.subtract(firstBid).divide(symbolDecimal, 8, RoundingMode.DOWN);
						if (spread.compareTo(minSpread) < 0) { discardRecovery.reset(symbol); return PriceDiscardReasonEnum.SPREAD_MIN; }
						if (spread.compareTo(maxSpread) > 0) { discardRecovery.reset(symbol); return PriceDiscardReasonEnum.SPREAD_MAX; }
					}
				} catch (Exception e) { log.error("{}:{},点差过滤异常：{}", symbol, quotationConf, e.getMessage()); }
				// 2、丢弃过滤：超过正数阈值先丢弃；仅显式启用恢复的品种可以确认新的价格基准。
				boolean recovered = false;
				BigDecimal discard = confJson.getBigDecimal("discard");
				if (discard != null && discard.signum() > 0 && lastSymbolBid != null
					&& difference.abs().compareTo(discard) > 0) {
					StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);
					try {
						JSONObject recovery = confJson.getJSONObject("discardRecovery");
						if (recovery != null && Boolean.TRUE.equals(recovery.getBoolean("enabled"))) {
							BigDecimal maxSpreadPoints = recovery.getBigDecimal("maxSpreadPoints");
							recovered = discardRecovery.confirm(symbol, source, timestamp, firstBid, firstAsk,
								lastSymbolBid, discard.multiply(symbolDecimal),
								maxSpreadPoints == null ? null : maxSpreadPoints.multiply(symbolDecimal));
						} else discardRecovery.reset(symbol);
					} catch (RuntimeException e) {
						discardRecovery.reset(symbol);
						log.warn("报价恢复配置无效，保留丢弃判定，symbol={}", symbol);
					}
					if (!recovered) return PriceDiscardReasonEnum.DISCARD;
					log.warn("报价过滤基准已恢复，symbol={}, source={}, previousBid={}, newBid={}", symbol, source, lastSymbolBid, firstBid);
				} else discardRecovery.reset(symbol); // 阈值为0时关闭丢弃过滤；正常报价会中断之前的丢弃确认序列。
				// 3、普通过滤：超过ordinary点时先过滤filterNum条连续报价，再放行下一条。
				// 已确认丢弃恢复的报价直接建立新基准，避免再次被普通过滤而陷入循环。
				try {
					if (!recovered && confJson.containsKey("ordinary") && confJson.get("ordinary") != null
						&& confJson.containsKey("filterNum") && confJson.get("filterNum") != null && lastSymbolBid != null) {
						BigDecimal ordinary = confJson.getBigDecimal("ordinary");
						Integer filterNum = confJson.getInteger("filterNum");
						boolean symbolFilterNumBl = StaticCacheInfo.filterSymbolBidNumMap.containsKey(symbol);
						if (difference.abs().compareTo(ordinary) > 0) {
							StaticCacheInfo.filterSymbolBidNumMap.put(symbol, symbolFilterNumBl ? StaticCacheInfo.filterSymbolBidNumMap.get(symbol) + 1 : 1);
							if (StaticCacheInfo.filterSymbolBidNumMap.get(symbol) <= filterNum) return PriceDiscardReasonEnum.ORDINARY;
						}
					}
				} catch (Exception e) { log.error("{}:{},普通过滤级别异常：{}", symbol, quotationConf,  e.getMessage()); }
			}
			discardRecovery.reset(symbol);
			StaticCacheInfo.filterLastSymbolBidMap.put(symbol, firstBid);
			StaticCacheInfo.filterSymbolBidNumMap.remove(symbol);
		} catch (Exception e) {
			log.error("{}:{}, 价格过滤:{}", symbol, quotationConf, e.getMessage());
		}
		return PriceDiscardReasonEnum.NORMAL;
	}

	/**
	 * 价格薄加点差
	 * @param spreadConfStr
	 * @param priceBook
	 * @param symbolDecimal
	 * @param lastVary
	 * @param tradeSymbol
	 * @param accountGroupId
	 */
	private void priceBookSpread(String spreadConfStr, String priceBook, BigDecimal symbolDecimal, Boolean lastVary, String tradeSymbol, Long accountGroupId) {
		try {
			JSONObject spreadJson = JSON.parseObject(spreadConfStr);
			SymbolDepthDTO symbolDepth = JSON.parseObject(priceBook, SymbolDepthDTO.class); // 价格
			// 加点差
			if (spreadJson != null && spreadJson.containsKey("type")) {
				String spreadType = spreadJson.getString("type");
				JSONObject valueJson = spreadJson.getJSONObject(spreadType);
				BigDecimal buySpread = valueJson.getBigDecimal("buy");

				List<DepthDataDTO> askList = symbolDepth.getAsks();
				List<DepthDataDTO> bidList = symbolDepth.getBids();
				if (spreadType.equals("fixed")) {
					// 固定点差
					// 循环加点差买价深度薄 新卖盘价（买价） = 买盘价（卖一价） + 买价固定点差 + (卖盘当前深度层级卖盘价（买价） - 买一价)
					BigDecimal askFirst = askList.get(0).getPrice(); // 卖盘（买价）第一个价格
					BigDecimal bidFirst = bidList.get(0).getPrice(); // 买盘（卖价）第一个价格
					for (int i = 0; i < askList.size(); i++) {
						DepthDataDTO ask = askList.get(i);
						ask.setPrice(bidFirst.add(buySpread.multiply(symbolDecimal))
							.add(ask.getPrice().subtract(askFirst)));
						askList.set(i, ask);
					}
					// 循环加点差卖价深度薄 新买盘价（卖价） = 买盘价（卖价）【无需操作】
				} else if (spreadType.equals("float")) {
					// 浮动点差
					// 循环加点差买价深度薄 新卖盘价（买价） = 卖盘价（买价） + 买价浮动点差
					for (int i = 0; i < askList.size(); i++) {
						DepthDataDTO ask = askList.get(i);
						ask.setPrice(ask.getPrice().add(buySpread.multiply(symbolDecimal)));
						askList.set(i, ask);
					}
					// 循环加点差卖价深度薄 新买盘价（卖价） = 买盘价（卖价） 【无需操作】
				}

				// 发送加点后报价至RabbitMQ
				sendPriceRabbit(symbolDepth.getTs(), symbolDepth.getQuoteSourceCode(),
					bidList.get(0).getPrice(), bidList.get(0).getAmount(), askList.get(0).getPrice(), askList.get(0).getAmount(), lastVary, tradeSymbol, accountGroupId);
				// 发送加点后深度至RabbitMQ
				sendDepthRabbit(symbolDepth.getTs(), symbolDepth.getQuoteSourceCode(), bidList, askList, tradeSymbol, accountGroupId);
			}
		} catch (Exception e) {
			log.error("价格薄加点差异常：", e);
		}
	}

	/**
	 * 发送价格 Feign
	 * @param ts
	 * @param quoteSource
	 * @param bid
	 * @param bidSize
	 * @param ask
	 * @param askSize
	 * @param lastVary
	 * @param tradeSymbol
	 * @param accountGroupId
	 */
	private void sendPriceFeign(Long ts, String quoteSource, BigDecimal bid, BigDecimal bidSize, BigDecimal ask, BigDecimal askSize, Boolean lastVary, String tradeSymbol, Long accountGroupId) {
		// TODO trade-weboskcet 部署多个时，需要发送到所有实例

		SymbolPriceDTO symbolPriceDTO = new SymbolPriceDTO(quoteSource, tradeSymbol, accountGroupId, new PriceDataDTO(ts, ask, askSize, bid, bidSize));
		// 加点差后的价格加入交易品种和交易账户组，并保存Redis
		if (tradeSymbol != null && accountGroupId != null) {
			// Redis 保存加点后报价数据
			bladeRedis.getHashOps().put(RedisKey.MARKET_SPREAD_PRICE, tradeSymbol + "-" + accountGroupId, JSON.toJSONString(symbolPriceDTO));
		}

		// 推送行情到 WS
		if (lastVary) { // 价格发生改变推送数据
			sendMarketThreadPool.execute(() -> {
				priceSendClient.sendPrice(symbolPriceDTO);
			});
		}
	}

	/**
	 * 发送深度 Feign
	 * @param ts
	 * @param quoteSource
	 * @param bids
	 * @param asks
	 * @param tradeSymbol
	 * @param accountGroupId
	 */
	private void sendDepthFeign(Long ts, String quoteSource, List<DepthDataDTO> bids, List<DepthDataDTO> asks, String tradeSymbol, Long accountGroupId) {
		// TODO trade-weboskcet 部署多个时，需要发送到所有实例

		SymbolDepthDTO symbolDepthDTO = new SymbolDepthDTO(ts, quoteSource, tradeSymbol, accountGroupId, asks, bids);
		// 加点差后的深度加入交易品种和交易账户组，并保存Redis
		if (tradeSymbol != null && accountGroupId != null) {
			// Redis 保存加点后深度数据
			bladeRedis.getHashOps().put(RedisKey.MARKET_SPREAD_DEPTH, tradeSymbol + "-" + accountGroupId, JSON.toJSONString(symbolDepthDTO));
		}

		// 推送深度到 WS
		sendMarketThreadPool.execute(() -> {
			priceSendClient.sendDepth(symbolDepthDTO);
		});
	}

	/**
	 * 发送价格RabbitMQ
	 * @param ts
	 * @param quoteSource
	 * @param bid
	 * @param bidSize
	 * @param ask
	 * @param askSize
	 * @param lastVary
	 * @param tradeSymbol
	 * @param accountGroupId
	 */
	private void sendPriceRabbit(Long ts, String quoteSource, BigDecimal bid, BigDecimal bidSize, BigDecimal ask, BigDecimal askSize, Boolean lastVary, String tradeSymbol, Long accountGroupId) {

		// body 为消息体
		SymbolPriceDTO symbolPriceDTO = new SymbolPriceDTO(quoteSource, tradeSymbol, accountGroupId, new PriceDataDTO(ts, ask, askSize, bid, bidSize));

		// 加点差后的价格加入交易品种和交易账户组，并保存Redis
		if (tradeSymbol != null && accountGroupId != null) {
			// Redis 保存加点后报价数据
			bladeRedis.getHashOps().put(RedisKey.MARKET_SPREAD_PRICE, tradeSymbol + "-" + accountGroupId, JSON.toJSONString(symbolPriceDTO));
		}

		// 推送行情到 RabbitMQ （行情源基础行情）
//		System.out.println("【Price】" + quoteSourceSymbol + " - " + JSON.toJSONString(topicBody));
		if (lastVary) { // 价格发生改变推送数据
			marketQuotePublisher.price(symbolPriceDTO);
		}
	}

	private void sendDepthRabbit(Long ts, String quoteSource, List<DepthDataDTO> bids, List<DepthDataDTO> asks, String tradeSymbol, Long accountGroupId) {
		// body :消息体
		SymbolDepthDTO symbolDepthDTO = new SymbolDepthDTO(ts, quoteSource, tradeSymbol, accountGroupId, asks, bids);

		// 加点差后的深度加入交易品种和交易账户组，并保存Redis
		if (tradeSymbol != null && accountGroupId != null) {
			// Redis 保存加点后深度数据
			bladeRedis.getHashOps().put(RedisKey.MARKET_SPREAD_DEPTH, tradeSymbol + "-" + accountGroupId, JSON.toJSONString(symbolDepthDTO));
		}

		// 推送深度到 RabbitMQ（节流：同 symbol 最多每 200ms 推一次）
		String depthKey = (tradeSymbol != null ? tradeSymbol : "_") + "-" + accountGroupId;
		long now = System.currentTimeMillis();
		Long lastSent = depthLastSentMs.get(depthKey);
		if (lastSent == null || now - lastSent >= DEPTH_THROTTLE_MS) {
			depthLastSentMs.put(depthKey, now);
			marketQuotePublisher.depth(symbolDepthDTO);
		}
	}
}
