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
package org.trade.market.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.market.entity.SymbolKlineEntity;
import org.trade.market.vo.SaveKlineVO;
import org.trade.market.vo.SymbolKlineVO;
import org.trade.market.excel.SymbolKlineExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 产品K线数据 服务类
 *
 * @since 2025-05-15
 */
public interface ISymbolKlineService extends IService<SymbolKlineEntity> {
	/**
	 * 自定义分页
	 */
	IPage<SymbolKlineVO> selectSymbolKlinePage(IPage<SymbolKlineVO> page, SymbolKlineVO symbolKline);


	/**
	 * 导出数据
	 */
	List<SymbolKlineExcel> exportSymbolKline(Wrapper<SymbolKlineEntity> queryWrapper);

	/**
	 * 查询单条K线数据
	 */
	SymbolKlineEntity queryRecordKline(String symbol, String klineType, Long timestamp);

	/**
	 * 查询最新1条K线数据
	 */
	SymbolKlineEntity queryLastKline(String symbol, String klineType);

	/**
	 * 查询K线历史数据
	 */
	List<String> queryKlineHistory(String symbol, String klineType, Long queryTime, Integer size, Long startKlineTime, Long endKlineTime);

	/**
	 * 保存更新单条K线数据
	 */
	void saveOrUpdateRecordKline(String symbol, String klineType, SaveKlineVO klineUpdateMin1);

}
