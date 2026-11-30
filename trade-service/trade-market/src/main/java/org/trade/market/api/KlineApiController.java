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
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("marketApi/kline")
@Tag(name = "K线数据接口")
public class KlineApiController extends BladeController {
    @org.springframework.beans.factory.annotation.Autowired
    private org.trade.market.service.impl.KlineWriter klineWriter;

    private long bucketStart(String symbol, long time, String type) {
        return klineWriter == null ? KlineUtil.convertKlineTypeTime(time, type) : klineWriter.bucketStart(symbol, time, type);
    }


	private final BladeRedis bladeRedis;
	private final ISymbolKlineService symbolKlineService;

	/**
	 * 产品最新Ticker
	 */
	@GetMapping("/symbol/newTicker/{symbol}")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "产品最新Ticker", description = "传入symbolKline")
	public R<SymbolNewTickerVO> newTicker(@PathVariable("symbol") String symbol) {
        // 直接取最新日柱，历史修复不会把 ticker 倒退到历史日期。
        SymbolKlineEntity latest = symbolKlineService.queryLastKline(symbol, KlineTypeEnum.DAY1.getCode());
        if (latest == null) return R.data(null);
        SymbolNewTickerVO symbolNewTickerVO = new SymbolNewTickerVO();
        symbolNewTickerVO.setSymbol(symbol);
        symbolNewTickerVO.setTime(latest.getKlineTime());
        symbolNewTickerVO.setOpen(latest.getOpen());
        symbolNewTickerVO.setHigh(latest.getHigh());
        symbolNewTickerVO.setLow(latest.getLow());
        symbolNewTickerVO.setClose(latest.getClose());

		// 加入最新一分钟的最新变化
		long nowMin1Time = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), KlineTypeEnum.MIN1.getCode());
		SaveKlineVO newMin1Ohlc = statisNewKline(symbol, nowMin1Time, null);
		if (newMin1Ohlc != null) {
			Long dayTime = bucketStart(symbol, newMin1Ohlc.getTimestamp(), KlineTypeEnum.DAY1.getCode());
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
	@Operation(summary = "产品K线数据-数量", description = "返回数据格式：timestamp(时间), open(开), high(高), low(低), close(收)")
	public R<List<String>> klineList(@Valid SymbolKlineSearchVO symbolKlineSearch) {
		List<String> klineList = new ArrayList<>(symbolKlineService.queryKlineHistory(symbolKlineSearch.getSymbol(), symbolKlineSearch.getKlineType(), symbolKlineSearch.getKlineTime(), symbolKlineSearch.getSize(), null, null));

		// 加入最新一分钟的最新变化
        long nowMin1Time = KlineUtil.convertKlineTypeTime(System.currentTimeMillis(), KlineTypeEnum.MIN1.getCode());
        long bucket = bucketStart(symbolKlineSearch.getSymbol(), nowMin1Time, symbolKlineSearch.getKlineType());
        SaveKlineVO live = statisNewKline(symbolKlineSearch.getSymbol(), nowMin1Time, null);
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
		return R.data(klineList);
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
	 * @param lastClose
	 * @return
	 */
	private SaveKlineVO statisNewKline(String symbol, Long keyTime, BigDecimal lastClose) {
		String key = RedisKey.MARKET_PRICE_1MIN + ":" + symbol + ":" + keyTime;
        List<Object> prices = bladeRedis.getListOps().range(key, 0, -1);
        return prices == null || prices.isEmpty() ? null : org.trade.market.util.MinuteBars.aggregate(keyTime, prices);
    }

}
