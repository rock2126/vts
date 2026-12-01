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
package org.trade.market.mapper;

import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.vo.SymbolKlineSearchVO;
import org.trade.market.vo.SymbolKlineVO;
import org.trade.market.excel.SymbolKlineExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import org.trade.market.vo.SaveKlineVO;

/**
 * 产品K线数据 Mapper 接口
 *
 * @author wynn
 * @since 2025-05-15
 */
public interface SymbolKlineMapper extends BaseMapper<SymbolKlineEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param symbolKline
	 * @return
	 */
	List<SymbolKlineVO> selectSymbolKlinePage(IPage page, SymbolKlineVO symbolKline);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<SymbolKlineExcel> exportSymbolKline(@Param("ew") Wrapper<SymbolKlineEntity> queryWrapper);

	/**
	 * 产品K线数据 分页（优化）
	 *
	 * @param symbolKlineSearch
	 * @return
	 */
	List<String> symbolKlineHistory(SymbolKlineSearchVO symbolKlineSearch);

    /** 创建品种锁行；必须在事务内与 lockSymbol 配合使用。 */
    void ensureWriteLock(@Param("symbol") String symbol);

    /** 持有数据库行锁直到整批分钟柱和派生周期提交。 */
    String lockSymbol(@Param("symbol") String symbol);

    /** 以业务唯一键替换完整 OHLC；onlyMissing 保留已有柱。 */
    int upsertBar(@Param("symbol") String symbol, @Param("type") String type,
                  @Param("bar") org.trade.market.vo.SaveKlineVO bar, @Param("onlyMissing") boolean onlyMissing);

    int mergeTicks(@Param("symbol") String symbol, @Param("bar") org.trade.market.vo.SaveKlineVO bar);
    int upsertLocalParent(@Param("symbol") String symbol, @Param("type") String type,
                  @Param("bar") org.trade.market.vo.SaveKlineVO bar, @Param("live") boolean live,
                  @Param("complete") boolean complete);
    int removeEmptyParent(@Param("symbol") String symbol, @Param("type") String type, @Param("time") long time);

    /** 在 [from,to) 内按时间取首开、末收及最高最低。 */
    SymbolKlineEntity aggregateBars(@Param("symbol") String symbol, @Param("type") String type,
                                    @Param("from") long from, @Param("to") long to);
    SymbolKlineEntity aggregateLiveBars(@Param("symbol") String symbol, @Param("type") String type,
        @Param("from") long from, @Param("to") long to,
        @Param("coverage") org.trade.market.history.HistoryProgress coverage, @Param("liveDay") long liveDay);
    int clearHistoryParent(@Param("symbol") String symbol, @Param("type") String type, @Param("time") long time);
    /** 获取当前数据库最新柱，回填时不得以历史日柱覆盖 ticker。 */
    SymbolKlineEntity latestBar(@Param("symbol") String symbol, @Param("type") String type);
    List<Long> validMinuteTimes(@Param("symbol") String symbol, @Param("times") List<Long> times);

    /** 用有效来源柱修复旧的非法 OHLC；不会替换已有合法分钟柱。 */
    int repairInvalidMinute(@Param("symbol") String symbol, @Param("bar") org.trade.market.vo.SaveKlineVO bar);
    /** Mark only M1 actually returned by this history source; old local-only rows are not evidence. */
    void upsertHistoryMinutes(@Param("symbol") String symbol, @Param("bars") List<SaveKlineVO> bars,
                              @Param("identity") String identity);
    SymbolKlineEntity aggregateHistoryBars(@Param("symbol") String symbol, @Param("type") String type, @Param("identity") String identity,
                                          @Param("from") long from, @Param("to") long to);
    int markHistoryParent(@Param("symbol") String symbol, @Param("type") String type, @Param("time") long time,
                          @Param("identity") String identity, @Param("coveredUntil") long coveredUntil);
    boolean historyDayReady(@Param("symbol") String symbol, @Param("identity") String identity,
                            @Param("from") long from, @Param("to") long to);
}
