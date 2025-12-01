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
}
