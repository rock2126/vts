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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.trade.market.history.HistoryCalendar;
import org.trade.market.history.Mt5HistoryProperties;
import org.trade.market.conf.RedisConfig;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.vo.SymbolKlineSearchVO;
import org.trade.market.vo.SymbolKlineVO;
import org.trade.market.excel.SymbolKlineExcel;
import org.trade.market.mapper.SymbolKlineMapper;
import org.trade.market.service.ISymbolKlineService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.market.vo.SymbolNewTickerVO;

import java.math.BigDecimal;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * 产品K线数据 服务实现类
 *
 * @since 2025-05-15
 */
@Slf4j
@Service
public class SymbolKlineServiceImpl extends ServiceImpl<SymbolKlineMapper, SymbolKlineEntity> implements ISymbolKlineService {

	@Autowired
	private BladeRedis bladeRedis;

	@Value("${market.quotes.required-quote-source:}")
	private String requiredQuoteSource = "";
	@Autowired
	private Mt5HistoryProperties brokerHistory;

	@Override
	public IPage<SymbolKlineVO> selectSymbolKlinePage(IPage<SymbolKlineVO> page, SymbolKlineVO symbolKline) {
		return page.setRecords(baseMapper.selectSymbolKlinePage(page, symbolKline));
	}

	@Override
	public List<SymbolKlineExcel> exportSymbolKline(Wrapper<SymbolKlineEntity> queryWrapper) {
		return baseMapper.exportSymbolKline(queryWrapper);
	}

	@Override
	public SymbolKlineEntity queryRecordKline(String symbol, String klineType, Long timestamp) {
		QueryWrapper<SymbolKlineEntity> symbolKlineQW = new QueryWrapper<>();
		symbolKlineQW.eq("symbol", symbol);
		symbolKlineQW.eq("kline_type", klineType);
		symbolKlineQW.eq("kline_time", timestamp);
		return super.getOne(symbolKlineQW);
	}

	@Override
	public SymbolKlineEntity queryLastKline(String symbol, String klineType) {
		return baseMapper.latestBar(symbol, klineType);
	}

	@Override
	public List<String> queryKlineHistory(String symbol, String klineType, Long queryTime, Integer size, Long startKlineTime, Long endKlineTime) {
		SymbolKlineSearchVO symbolKlineSearch = new SymbolKlineSearchVO();
		symbolKlineSearch.setSymbol(symbol);
		symbolKlineSearch.setKlineType(klineType);
		symbolKlineSearch.setKlineTime(queryTime);
		if (size != null) symbolKlineSearch.setSize(size);
		symbolKlineSearch.setStartKlineTime(startKlineTime);
		symbolKlineSearch.setEndKlineTime(endKlineTime);
		if (requiredQuoteSource.isBlank() || !brokerHistory.isEnabled()) {
			return baseMapper.symbolKlineHistory(symbolKlineSearch);
		}

		symbolKlineSearch.setBrokerConfirmed(true);
		int limit = symbolKlineSearch.getSize();
		if (limit < Integer.MAX_VALUE) {
			symbolKlineSearch.setSize(limit + 1);
		}
		String calendar = calendarZone(symbol);
		long now = System.currentTimeMillis();
		return baseMapper.symbolKlineHistory(symbolKlineSearch).stream()
			.filter(row -> isVisibleBar(row, klineType, calendar, now))
			.limit(limit)
			.map(row -> row.substring(0, row.lastIndexOf(',')))
			.toList();
	}

	private String calendarZone(String symbol) {
		for (var route : brokerHistory.getRoutes()) {
			if (symbol.equals(route.getSymbol())) {
				return route.getCalendarZone();
			}
		}
		return brokerHistory.getCalendarZone();
	}

	private static boolean isVisibleBar(String row, String klineType, String calendar, long now) {
		if ("1min".equals(klineType)) {
			return true;
		}
		long start = Long.parseLong(row.substring(0, row.indexOf(',')));
		long confirmedUntil = Long.parseLong(row.substring(row.lastIndexOf(',') + 1));
		var bucket = HistoryCalendar.bucket(start, klineType, calendar);
		// 已收盘的聚合柱须等券商确认到周期末。
		return start == bucket.start() && (now < bucket.end() || confirmedUntil >= bucket.end());
	}

	@Override
	public void saveOrUpdateRecordKline(String symbol, String klineType, SaveKlineVO klineUpdateMin1) {
		if (klineUpdateMin1 == null) {
			return;
		}
		try {
			Long timestamp = klineUpdateMin1.getTimestamp();
			SymbolKlineEntity lastSymbolKline = queryRecordKline(symbol, klineType, timestamp);

			if (lastSymbolKline == null) {
				lastSymbolKline = new SymbolKlineEntity();
				lastSymbolKline.setSymbol(symbol);
				lastSymbolKline.setKlineType(klineType);
				lastSymbolKline.setKlineTime(timestamp);
				lastSymbolKline.setOpen(klineUpdateMin1.getOpen());
				lastSymbolKline.setHigh(klineUpdateMin1.getHigh());
				lastSymbolKline.setLow(klineUpdateMin1.getLow());
			} else {
				if (klineUpdateMin1.getHigh().compareTo(lastSymbolKline.getHigh()) > 0) {
					lastSymbolKline.setHigh(klineUpdateMin1.getHigh());
				}
				if (klineUpdateMin1.getLow().compareTo(lastSymbolKline.getLow()) < 0) {
					lastSymbolKline.setLow(klineUpdateMin1.getLow());
				}
			}
			lastSymbolKline.setClose(klineUpdateMin1.getClose());
			super.saveOrUpdate(lastSymbolKline);

			updateRedisKline(symbol, klineType, timestamp, lastSymbolKline.getOpen(), lastSymbolKline.getHigh(), lastSymbolKline.getLow(), lastSymbolKline.getClose());
			if (klineType.equals(KlineTypeEnum.DAY1.getCode())) {
				updateRedisTicker(symbol, timestamp, lastSymbolKline.getOpen(), lastSymbolKline.getHigh(), lastSymbolKline.getLow(), lastSymbolKline.getClose());
			}
		} catch (Exception e) {
			log.error("保存更新单条K线数据异常：", e);
		}
	}

	/**
	 * 更新 Redis 中的K线
	 */
	private void updateRedisKline(String symbol, String klineType, Long klineTime, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
		Thread thread = new Thread(() -> {
			String redisKey = RedisConfig.KLINE + ":" + symbol + ":" + klineType;
			String saveKline = klineTime + "," + open.toPlainString() + "," + high.toPlainString()
				+ "," + low + "," + close.toPlainString();
			// 更新指定分数的值
			bladeRedis.getZSetOps().removeRangeByScore(redisKey, Double.valueOf(klineTime), Double.valueOf(klineTime));
			bladeRedis.getZSetOps().add(redisKey, saveKline, Double.valueOf(klineTime));
			removeDataAfterRank500(redisKey, saveKline);
		});
		thread.start();
	}

	/**
	 * 更新 Redis 中的Ticker
	 */
	private void updateRedisTicker(String symbol, Long klineTime, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
		Thread thread = new Thread(() -> {
			SymbolNewTickerVO symbolNewTicker = new SymbolNewTickerVO();
			symbolNewTicker.setSymbol(symbol);
			symbolNewTicker.setTime(klineTime);
			symbolNewTicker.setOpen(open);
			symbolNewTicker.setHigh(high);
			symbolNewTicker.setLow(low);
			symbolNewTicker.setClose(close);
			bladeRedis.getHashOps().put(RedisKey.MARKET_NEW_TICKER, symbol, symbolNewTicker);
		});
		thread.start();
	}

	/**
	 * 按分数从高到低删除排名 500 以后的数据
	 *
	 * @param key Sorted Set 的键名
	 */
	private void removeDataAfterRank500(String key, String saveKline) {
		// 获取排名 500 的元素的分数
		Set<Object> klineSet = bladeRedis.getZSetOps().reverseRangeByScore(key, Double.MIN_VALUE, Double.MAX_VALUE, 500, 1);
		Iterator<Object> iterator = klineSet.iterator();
		if (iterator.hasNext()) {
			String delKline = iterator.next().toString();
			String[] klineSplit = delKline.split(",");
			// 删除分数小于等于500排名以后的元素
			bladeRedis.getZSetOps().removeRangeByScore(key, Double.MIN_VALUE, Double.parseDouble(klineSplit[0]));
			log.info("{}; 保存新数据：{}， 删除K线时间小于等于 {} 的数据", key, saveKline, delKline);
		}
	}

}
