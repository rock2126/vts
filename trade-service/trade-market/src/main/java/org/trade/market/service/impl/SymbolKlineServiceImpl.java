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

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 产品K线数据 服务实现类
 *
 * @author wynn
 * @since 2025-05-15
 */
@Slf4j
@Service
public class SymbolKlineServiceImpl extends ServiceImpl<SymbolKlineMapper, SymbolKlineEntity> implements ISymbolKlineService {

	@Autowired
	private BladeRedis bladeRedis;

    @org.springframework.beans.factory.annotation.Value("${market.quotes.required-quote-source:}")
    private String requiredQuoteSource = "";
    @Autowired
    private org.trade.market.history.Mt5HistoryProperties brokerHistory;

	@Override
	public IPage<SymbolKlineVO> selectSymbolKlinePage(IPage<SymbolKlineVO> page, SymbolKlineVO symbolKline) {
		return page.setRecords(baseMapper.selectSymbolKlinePage(page, symbolKline));
	}


	@Override
	public List<SymbolKlineExcel> exportSymbolKline(Wrapper<SymbolKlineEntity> queryWrapper) {
		List<SymbolKlineExcel> symbolKlineList = baseMapper.exportSymbolKline(queryWrapper);
		//symbolKlineList.forEach(symbolKline -> {
		//	symbolKline.setTypeName(DictCache.getValue(DictEnum.YES_NO, SymbolKline.getType()));
		//});
		return symbolKlineList;
	}

	/**
	 * 查询单条K线数据
	 * @param symbol
	 * @param klineType
	 * @param timestamp
	 */
	@Override
	public SymbolKlineEntity queryRecordKline(String symbol, String klineType, Long timestamp) {
		QueryWrapper<SymbolKlineEntity> symbolKlineQW = new QueryWrapper<>();
		symbolKlineQW.eq("symbol", symbol);
		symbolKlineQW.eq("kline_type", klineType);
		symbolKlineQW.eq("kline_time", timestamp);
		SymbolKlineEntity symbolKline = super.getOne(symbolKlineQW);
		return symbolKline;
	}

	/**
	 * 查询最新1条K线数据
	 * @param symbol
	 * @param klineType
	 * @return
	 */
	@Override
	public SymbolKlineEntity queryLastKline(String symbol, String klineType) {
		return baseMapper.latestBar(symbol, klineType);
	}

	/**
	 * 查询K线历史数据
	 * @param symbol
	 * @param klineType
	 * @param queryTime
	 * @param size
	 * @param startKlineTime
	 * @param endKlineTime
	 * @return
	 */
	@Override
	public List<String> queryKlineHistory(String symbol, String klineType, Long queryTime, Integer size, Long startKlineTime, Long endKlineTime) {
		SymbolKlineSearchVO symbolKlineSearch = new SymbolKlineSearchVO();
		symbolKlineSearch.setSymbol(symbol);
		symbolKlineSearch.setKlineType(klineType);
		symbolKlineSearch.setKlineTime(queryTime);
		if (size != null) symbolKlineSearch.setSize(size);
		symbolKlineSearch.setStartKlineTime(startKlineTime);
		symbolKlineSearch.setEndKlineTime(endKlineTime);
        if (requiredQuoteSource.isBlank() || !brokerHistory.isEnabled())
            return baseMapper.symbolKlineHistory(symbolKlineSearch);
        // 券商模式的历史页只返回已确认的柱。尚未完成校准的已收盘柱留待下一次请求。
        symbolKlineSearch.setBrokerConfirmed(true);
        int limit = symbolKlineSearch.getSize();
        if (limit < Integer.MAX_VALUE) symbolKlineSearch.setSize(limit + 1);
        String zone = brokerHistory.getCalendarZone();
        for (var route : brokerHistory.getRoutes()) {
            if (symbol.equals(route.getSymbol())) { zone = route.getCalendarZone(); break; }
        }
        final String calendar = zone;
        final long now = System.currentTimeMillis();
        return baseMapper.symbolKlineHistory(symbolKlineSearch).stream().filter(row -> {
            if ("1min".equals(klineType)) return true;
            long start = Long.parseLong(row.substring(0, row.indexOf(',')));
            var bucket = org.trade.market.history.HistoryCalendar.bucket(start, klineType, calendar);
            long confirmedUntil = Long.parseLong(row.substring(row.lastIndexOf(',') + 1));
            return start == bucket.start() && (confirmedUntil >= bucket.end() || now < bucket.end());
        }).limit(limit).map(row -> row.substring(0, row.lastIndexOf(','))).toList();
	}

	/**
	 * 保存更新单条K线数据
	 * @param symbol
	 * @param klineType
	 * @param klineUpdateMin1
	 */
	@Override
	public void saveOrUpdateRecordKline(String symbol, String klineType, SaveKlineVO klineUpdateMin1) {
		try {
			if (klineUpdateMin1 != null) {
				Long timestamp = klineUpdateMin1.getTimestamp();
				// 上一次K线
				SymbolKlineEntity lastSymbolKline = queryRecordKline(symbol, klineType, timestamp);

				// 更新保存K线
				if (lastSymbolKline != null) {
					// 更新K线数据
					if (klineUpdateMin1.getHigh().compareTo(lastSymbolKline.getHigh()) > 0) lastSymbolKline.setHigh(klineUpdateMin1.getHigh());
					if (klineUpdateMin1.getLow().compareTo(lastSymbolKline.getLow()) < 0) lastSymbolKline.setLow(klineUpdateMin1.getLow());
					lastSymbolKline.setClose(klineUpdateMin1.getClose());
				} else {
					lastSymbolKline = new SymbolKlineEntity();
					lastSymbolKline.setSymbol(symbol);
					lastSymbolKline.setKlineType(klineType);
					lastSymbolKline.setKlineTime(timestamp);
					lastSymbolKline.setOpen(klineUpdateMin1.getOpen());
					lastSymbolKline.setHigh(klineUpdateMin1.getHigh());
					lastSymbolKline.setLow(klineUpdateMin1.getLow());
					lastSymbolKline.setClose(klineUpdateMin1.getClose());
				}
				super.saveOrUpdate(lastSymbolKline);

				// 更新 Redis 中的K线和Ticker
				updateRedisKline(symbol, klineType, timestamp, lastSymbolKline.getOpen(), lastSymbolKline.getHigh(), lastSymbolKline.getLow(), lastSymbolKline.getClose());
				if (klineType.equals(KlineTypeEnum.DAY1.getCode())) updateRedisTicker(symbol, timestamp, lastSymbolKline.getOpen(), lastSymbolKline.getHigh(), lastSymbolKline.getLow(), lastSymbolKline.getClose());
			}
		} catch (Exception e) {
			log.error("保存更新单条K线数据异常：", e);
		}
	}

	/**
	 * 更新 Redis 中的K线
	 * @param symbol
	 * @param klineType
	 * @param klineTime
	 * @param open
	 * @param high
	 * @param low
	 * @param close
	 */
	private void updateRedisKline(String symbol, String klineType, Long klineTime, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
		Thread thread = new Thread(() -> {
			// 更新 Redis
			String redisKey = RedisConfig.KLINE + ":" + symbol + ":" + klineType;
			// 时间,开,高,低,收
			StringBuilder klineBuilder = new StringBuilder();
			klineBuilder.append(klineTime).append(",");
			klineBuilder.append(open.toPlainString()).append(",");
			klineBuilder.append(high.toPlainString()).append(",");
			klineBuilder.append(low).append(",");
			klineBuilder.append(close.toPlainString());
			String saveKline = klineBuilder.toString();
			// 更新指定分数的值
			bladeRedis.getZSetOps().removeRangeByScore(redisKey, Double.valueOf(klineTime), Double.valueOf(klineTime));
			bladeRedis.getZSetOps().add(redisKey, saveKline, Double.valueOf(klineTime));
			// redis只保留500条
			removeDataAfterRank500(redisKey, saveKline);
		});
		thread.start(); // 启动线程
	}

	/**
	 * 更新 Redis 中的Ticker
	 * @param symbol
	 * @param klineTime
	 * @param open
	 * @param high
	 * @param low
	 * @param close
	 */
	private void updateRedisTicker(String symbol, Long klineTime, BigDecimal open, BigDecimal high, BigDecimal low, BigDecimal close) {
		Thread thread = new Thread(() -> {
			// 保存 Ticker 到 Redis
			SymbolNewTickerVO symbolNewTicker = new SymbolNewTickerVO();
			symbolNewTicker.setSymbol(symbol);
			symbolNewTicker.setTime(klineTime);
			symbolNewTicker.setOpen(open);
			symbolNewTicker.setHigh(high);
			symbolNewTicker.setLow(low);
			symbolNewTicker.setClose(close);
			bladeRedis.getHashOps().put(RedisKey.MARKET_NEW_TICKER, symbol, symbolNewTicker);
		});
		thread.start(); // 启动线程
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
