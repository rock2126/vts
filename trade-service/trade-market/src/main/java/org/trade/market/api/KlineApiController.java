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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springblade.common.constant.RedisKey;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.enums.KlineTypeEnum;
import org.trade.market.service.ISymbolKlineService;
import org.trade.market.utils.KlineUtil;
import org.trade.market.history.HistoryCalendar;
import org.trade.market.service.impl.KlineWriter;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.vo.SymbolKlineSearchVO;
import org.trade.market.vo.SymbolKlineTimeFrameVO;
import org.trade.market.vo.SymbolNewTickerVO;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * K线数据 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("marketApi/kline")
@Tag(name = "K线数据接口")
public class KlineApiController extends BladeController {
    private final BladeRedis bladeRedis;
    private final ISymbolKlineService symbolKlineService;
    private final KlineWriter klineWriter;

	/**
	 * 产品最新Ticker
	 */
	@GetMapping("/symbol/newTicker/{symbol}")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "产品最新Ticker", description = "传入symbolKline")
	public R<SymbolNewTickerVO> newTicker(@PathVariable("symbol") String symbol) {
        String type = KlineTypeEnum.DAY1.getCode();
        SymbolKlineEntity day = symbolKlineService.queryLastKline(symbol, type);
        long minute = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), "1min");
        SaveKlineVO live = currentMinute(symbol, minute);
        if (day == null && live == null) return R.data(null);
        long start = klineWriter.bucketStart(symbol, minute, type);
        SymbolNewTickerVO ticker = new SymbolNewTickerVO();
        ticker.setSymbol(symbol);
        if (live != null && (day == null || day.getKlineTime() < start)) {
            ticker.setTime(start);
            ticker.setOpen(live.getOpen()); ticker.setHigh(live.getHigh());
            ticker.setLow(live.getLow()); ticker.setClose(live.getClose());
        } else {
            boolean merge = live != null && day.getKlineTime() == start;
            ticker.setTime(day.getKlineTime()); ticker.setOpen(day.getOpen());
            ticker.setHigh(merge ? day.getHigh().max(live.getHigh()) : day.getHigh());
            ticker.setLow(merge ? day.getLow().min(live.getLow()) : day.getLow());
            ticker.setClose(merge ? live.getClose() : day.getClose());
        }
        return R.data(ticker);
	}

	/**
	 * 产品K线数据 数量
	 */
	@GetMapping("/symbol/klineList")
	@ApiOperationSupport(order = 30)
	@Operation(summary = "产品K线数据-数量", description = "返回数据格式：timestamp(时间), open(开), high(高), low(低), close(收)")
	public R<List<String>> klineList(@Valid SymbolKlineSearchVO symbolKlineSearch) {
		return R.data(listBars(symbolKlineSearch, klineWriter.calendarZone(symbolKlineSearch.getSymbol(), symbolKlineSearch.getKlineType())));
    }

    private List<String> listBars(SymbolKlineSearchVO symbolKlineSearch, String zone) {
        List<String> klineList = new ArrayList<>(symbolKlineService.queryKlineHistory(symbolKlineSearch.getSymbol(), symbolKlineSearch.getKlineType(), symbolKlineSearch.getKlineTime(), symbolKlineSearch.getSize(), null, null));

		// 加入最新一分钟的最新变化
        long nowMin1Time = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), KlineTypeEnum.MIN1.getCode());
        long bucket = HistoryCalendar.bucket(nowMin1Time, symbolKlineSearch.getKlineType(), zone).start();
        SaveKlineVO live = currentMinute(symbolKlineSearch.getSymbol(), nowMin1Time);
        Long queryEnd = symbolKlineSearch.getKlineTime();
        if (live != null && (queryEnd == null || nowMin1Time < queryEnd)) {
            String[] last = klineList.isEmpty() ? null : klineList.get(0).split(",");
            if (last != null && Long.parseLong(last[0]) == bucket) {
                last[2] = new BigDecimal(last[2]).max(live.getHigh()).toPlainString();
                last[3] = new BigDecimal(last[3]).min(live.getLow()).toPlainString();
                last[4] = live.getClose().toPlainString();
                klineList.set(0, String.join(",", last));
            } else if (last == null || Long.parseLong(last[0]) < bucket) {
                klineList.add(0, bucket + "," + live.getOpen().toPlainString() + "," + live.getHigh().toPlainString()
                    + "," + live.getLow().toPlainString() + "," + live.getClose().toPlainString());
            }
        }

        if (symbolKlineSearch.getSize() != null && symbolKlineSearch.getSize() > 0 && klineList.size() > symbolKlineSearch.getSize()) {
            klineList = new ArrayList<>(klineList.subList(0, symbolKlineSearch.getSize()));
        }
		return klineList;
	}

    public record ChartBucket(long start, long end, long chartTime) {}
    public record ChartHistory(List<String> bars, List<ChartBucket> buckets) {}

    /** 返回数据库游标时间、图表显示时间和后续周期边界，三个图表客户端共用同一交易日历。 */
    @GetMapping(value = "/symbol/klineList", params = "chart=true")
    public R<ChartHistory> chartHistory(@Valid SymbolKlineSearchVO search) {
        if (search.getSize() == null || search.getSize() > 500) search.setSize(500);
        String type = search.getKlineType();
        String zone = klineWriter.calendarZone(search.getSymbol(), type);
        List<String> bars = listBars(search, zone).stream().map(row -> {
            long start = Long.parseLong(row.substring(0, row.indexOf(',')));
            return row + "," + chartTime(start, type, zone);
        }).toList();
        List<ChartBucket> buckets = new ArrayList<>();
        // 1 至 30 分钟周期直接按 UTC 取整，其余周期由服务端计算，包含夏令时切换。
        if (!List.of("1min", "5min", "15min", "30min").contains(type)) {
            long cursor = System.currentTimeMillis();
            for (int i = 0; i < 32; i++) {
                var bucket = HistoryCalendar.bucket(cursor, type, zone);
                buckets.add(new ChartBucket(bucket.start(), bucket.end(), chartTime(bucket.start(), type, zone)));
                cursor = bucket.end();
            }
        }
        return R.data(new ChartHistory(bars, buckets));
    }

    // TradingView 的日、周、月标签用交易日期的 UTC 零点；数据库分页始终使用原始时间。
    static long chartTime(long start, String type, String zone) {
        if (!List.of("1day", "1week", "1mon").contains(type)) return start;
        return java.time.Instant.ofEpochMilli(start).atZone(org.trade.market.utils.BrokerZone.resolve(zone)).toLocalDate()
            .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
    }

	/**
	 * 产品K线数据 时间范围
	 */
	@GetMapping("/symbol/klineTimeFrame")
	@ApiOperationSupport(order = 30)
	@Operation(summary = "产品K线数据-时间范围", description = "返回数据格式：timestamp(时间), open(开), high(高), low(低), close(收)")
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
	 * @return
	 */
	private SaveKlineVO currentMinute(String symbol, Long keyTime) {
		String key = RedisKey.MARKET_PRICE_1MIN + ":" + symbol + ":" + keyTime;
        List<Object> prices = bladeRedis.getListOps().range(key, 0, -1);
        return prices == null || prices.isEmpty() ? null : org.trade.market.util.MinuteBars.aggregate(keyTime, prices);
    }

}
