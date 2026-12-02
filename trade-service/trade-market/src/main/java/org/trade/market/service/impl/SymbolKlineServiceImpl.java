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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.trade.market.history.HistoryCalendar;
import org.trade.market.history.Mt5HistoryProperties;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.vo.SymbolKlineSearchVO;
import org.trade.market.vo.SymbolKlineVO;
import org.trade.market.excel.SymbolKlineExcel;
import org.trade.market.mapper.SymbolKlineMapper;
import org.trade.market.service.ISymbolKlineService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * 产品K线数据 服务实现类
 *
 * @since 2025-05-15
 */
@Service
public class SymbolKlineServiceImpl extends ServiceImpl<SymbolKlineMapper, SymbolKlineEntity> implements ISymbolKlineService {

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
		if (limit <= 0) return List.of();
		String calendar = calendarZone(symbol);
		long now = System.currentTimeMillis();
		List<String> visible = new ArrayList<>();
		// 过滤可能跨越整页。用原始时间作为排他游标，保持与 SQL 降序一致。
		int pageSize = (int) Math.min(500L, (long) limit + 1);
		symbolKlineSearch.setSize(pageSize);
		while (visible.size() < limit) {
			List<String> rows = baseMapper.symbolKlineHistory(symbolKlineSearch);
			for (String row : rows) {
				if (isVisibleBar(row, klineType, calendar, now)) {
					visible.add(row.substring(0, row.lastIndexOf(',')));
					if (visible.size() == limit) return visible;
				}
			}
			if (rows.size() < pageSize) break;
			String oldest = rows.get(rows.size() - 1);
			symbolKlineSearch.setKlineTime(Long.parseLong(oldest.substring(0, oldest.indexOf(','))));
		}
		return visible;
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

}
