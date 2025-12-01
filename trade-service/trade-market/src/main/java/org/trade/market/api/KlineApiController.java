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
package org.trade.market.api;

import com.alibaba.fastjson.JSON;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.market.conf.RedisConfig;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.vo.SymbolKlineSearchVO;
import org.trade.market.vo.SymbolKlineTimeFrameVO;
import org.trade.market.vo.SymbolNewTickerVO;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * K线数据 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("marketApi/kline")
@Api(value = "K线数据", tags = "K线数据接口")
public class KlineApiController extends BladeController {

	private final BladeRedis bladeRedis;
	private final ISymbolKlineService symbolKlineService;

	/**
	 * 产品最新Ticker
	 */
	@GetMapping("/symbol/newTicker/{symbol}")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "产品最新Ticker", notes = "传入symbolKline")
	public R<SymbolNewTickerVO> newTicker(@PathVariable("symbol") String symbol) {
		SymbolNewTickerVO symbolNewTickerVO = (SymbolNewTickerVO) bladeRedis.getHashOps().get(RedisKey.MARKET_NEW_TICKER, symbol);
		if (symbolNewTickerVO == null) return R.data(null);

		// 加入最新一分钟的最新变化
		long nowMin1Time = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), KlineTypeEnum.MIN1.getCode());
		SaveKlineVO newMin1Ohlc = statisNewKline(symbol, nowMin1Time, null);
		if (newMin1Ohlc != null) {
			Long dayTime = KlineUtil.convertKlineTypeTime(newMin1Ohlc.getTimestamp(), KlineTypeEnum.DAY1.getCode());
			if (symbolNewTickerVO.getTime().equals(dayTime)) {
				if (newMin1Ohlc.getHigh().compareTo(symbolNewTickerVO.getHigh()) > 0) symbolNewTickerVO.setHigh(newMin1Ohlc.getHigh());
				if (newMin1Ohlc.getLow().compareTo(symbolNewTickerVO.getLow()) < 0) symbolNewTickerVO.setLow(newMin1Ohlc.getLow());
				symbolNewTickerVO.setClose(newMin1Ohlc.getClose());
				log.info("{} 产品最新Ticker加入最新行情变化：{}", JSON.toJSONString(symbolNewTickerVO), JSON.toJSONString(newMin1Ohlc));
			}
		}
		return R.data(symbolNewTickerVO);
	}

	/**
	 * 产品K线数据 数量
	 */
	@GetMapping("/symbol/klineList")
	@ApiOperationSupport(order = 30)
	@ApiOperation(value = "产品K线数据-数量", notes = "返回数据格式：timestamp(时间), open(开), high(高), low(低), close(收)")
	public R<List<String>> klineList(@Valid SymbolKlineSearchVO symbolKlineSearch) {
		List<String> klineList = new ArrayList<>();
		if (symbolKlineSearch.getFirst() != null && symbolKlineSearch.getFirst()) {
			// 首次请求在缓存中获取
			String redisKey = RedisConfig.KLINE + ":" + symbolKlineSearch.getSymbol() + ":" + symbolKlineSearch.getKlineType();
			// 获取指定分数范围内的元素，并按照分数从高到低排序
			Set<Object> cacheKlineSet = bladeRedis.getZSetOps().reverseRangeByScore(redisKey, Double.MIN_VALUE, Double.MAX_VALUE, 0, 500);
			if (cacheKlineSet.size() == 0) {
				// 从数据库中查询
				klineList = symbolKlineService.queryKlineHistory(symbolKlineSearch.getSymbol(), symbolKlineSearch.getKlineType(), symbolKlineSearch.getKlineTime(), symbolKlineSearch.getSize(), null, null);
				List<String> finalKlineList = klineList;
				Thread thread = new Thread(() -> {
					log.info("从数据库查询K线并写入缓存【{}】：{}", redisKey, finalKlineList.size());
					if (finalKlineList != null && finalKlineList.size() > 0) {
						for (String kline : finalKlineList) {
							String[] klineSplit = kline.split(",");
							bladeRedis.getZSetOps().add(redisKey, kline, Double.parseDouble(klineSplit[0]));
						}
					}
				});
				thread.start();
			} else {
				klineList = cacheKlineSet.stream().map(kline -> kline.toString()).collect(Collectors.toList());
				log.info("从缓存查询K线：{}", klineList.size());
			}
		}
		// 从数据库中查询
		klineList = symbolKlineService.queryKlineHistory(symbolKlineSearch.getSymbol(), symbolKlineSearch.getKlineType(), symbolKlineSearch.getKlineTime(), symbolKlineSearch.getSize(), null, null);

		// 加入最新一分钟的最新变化
		long nowMin1Time = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), KlineTypeEnum.MIN1.getCode());
		if (klineList.size() > 0) {
			SaveKlineVO newMin1Ohlc = statisNewKline(symbolKlineSearch.getSymbol(), nowMin1Time, null);
			String[] klineSplit = klineList.get(0).split(",");
			long klineTime = Long.parseLong(klineSplit[0]);
			if (nowMin1Time == klineTime && newMin1Ohlc != null) {
				// 更新行情
				if (newMin1Ohlc.getHigh().compareTo(new BigDecimal(klineSplit[2])) > 0) klineSplit[2] = newMin1Ohlc.getHigh().toPlainString();
				if (newMin1Ohlc.getLow().compareTo(new BigDecimal(klineSplit[3])) < 0) klineSplit[3] = newMin1Ohlc.getLow().toPlainString();
				klineSplit[4] = newMin1Ohlc.getClose().toPlainString();
				String newKline = String.join(",", klineSplit);
				log.info("{} 产品最新K线加入最新1分钟行情变化：{}", klineList.get(0), newKline);
				klineList.set(0, newKline);
			} else if ((nowMin1Time - KlineUtil.klineTypeDifference(symbolKlineSearch.getKlineType())) == klineTime &&
				(symbolKlineSearch.getKlineTime() != null && nowMin1Time <= symbolKlineSearch.getKlineTime()) && newMin1Ohlc != null) {
				List<String> newKlineList = new ArrayList<>();
				// 时间,开,高,低,收
				String kline = newMin1Ohlc.getTimestamp() + "," + klineSplit[4] + "," + newMin1Ohlc.getHigh() + "," + newMin1Ohlc.getLow() + "," + newMin1Ohlc.getClose();
				// 添加新元素到首位
				newKlineList.add(kline);
				// 添加原列表元素
				newKlineList.addAll(klineList);
				klineList = newKlineList;
				log.info("{} 产品新增最新K线：{}", newMin1Ohlc.getTimestamp(), kline);
			}
		}

		return R.data(klineList);
	}

	/**
	 * 产品K线数据 时间范围
	 */
	@GetMapping("/symbol/klineTimeFrame")
	@ApiOperationSupport(order = 30)
	@ApiOperation(value = "产品K线数据-时间范围", notes = "返回数据格式：timestamp(时间), open(开), high(高), low(低), close(收)")
	public R<List<String>> klineListTimeFrame(@Valid SymbolKlineTimeFrameVO symbolKlineTimeFrameVO) {
		List<String> klineList = new ArrayList<>();
		// 从数据库中查询
		klineList = symbolKlineService.queryKlineHistory(symbolKlineTimeFrameVO.getSymbol(), symbolKlineTimeFrameVO.getKlineType(), null , null,
			symbolKlineTimeFrameVO.getStartTime(), symbolKlineTimeFrameVO.getEndTime());
		return R.data(klineList);
	}

	/**
	 * 统计最新1分钟的K线
	 * @param symbol
	 * @param keyTime
	 * @param lastClose
	 * @return
	 */
	private SaveKlineVO statisNewKline(String symbol, Long keyTime, BigDecimal lastClose) {
		String key = RedisKey.MARKET_PRICE_1MIN + ":" + symbol + ":" + keyTime;
		// 统计1分钟高开低收
		List<Object> priceRange = bladeRedis.getListOps().range(key, 0, Long.MAX_VALUE);
		if (priceRange != null && priceRange.size() > 0) {
			String openStr = ((BigDecimal) priceRange.get(0)).stripTrailingZeros().toPlainString();
			BigDecimal open = lastClose == null ? new BigDecimal(openStr) : lastClose;	// 上一根K线收盘价是否存在
			BigDecimal high = new BigDecimal(openStr);
			BigDecimal low = new BigDecimal(openStr);
			BigDecimal close = (BigDecimal) priceRange.get(priceRange.size() - 1);
			for (Object obj : priceRange) {
				BigDecimal bigDecimal = new BigDecimal(String.valueOf(obj));
				if (high.compareTo(bigDecimal) < 0) high = bigDecimal;
				if (low.compareTo(bigDecimal) > 0) low = bigDecimal;
			}
			return new SaveKlineVO(keyTime, open, high, low, close);
		}
		return null;
	}

}
