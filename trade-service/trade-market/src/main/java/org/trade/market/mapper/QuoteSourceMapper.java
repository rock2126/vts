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

import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.vo.QuoteSourceVO;
import org.trade.market.excel.QuoteSourceExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.market.vo.SubscribeSymbolVO;

import java.util.List;

/**
 * 行情源配置 Mapper 接口
 *
 * @author BladeX
 * @since 2025-03-31
 */
public interface QuoteSourceMapper extends BaseMapper<QuoteSourceEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param quoteSource
	 * @return
	 */
	List<QuoteSourceVO> selectQuoteSourcePage(IPage page, QuoteSourceVO quoteSource);

	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<QuoteSourceExcel> exportQuoteSource(@Param("ew") Wrapper<QuoteSourceEntity> queryWrapper);

	/**
	 * 查询行情源订阅品种
	 * @param quoteSource
	 * @return
	 */
	List<SubscribeSymbolVO> subscribeSymbol(String quoteSourceCode);

}
