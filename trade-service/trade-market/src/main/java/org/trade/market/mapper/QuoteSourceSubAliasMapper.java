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

import org.trade.market.entity.QuoteSourceSubAliasEntity;
import org.trade.market.vo.QuoteSourceSubAliasVO;
import org.trade.market.excel.QuoteSourceSubAliasExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 行情源订阅别名 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-01
 */
public interface QuoteSourceSubAliasMapper extends BaseMapper<QuoteSourceSubAliasEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param quoteSourceSubAlias
	 * @return
	 */
	List<QuoteSourceSubAliasVO> selectQuoteSourceSubAliasPage(IPage page, QuoteSourceSubAliasVO quoteSourceSubAlias);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<QuoteSourceSubAliasExcel> exportQuoteSourceSubAlias(@Param("ew") Wrapper<QuoteSourceSubAliasEntity> queryWrapper);

}
