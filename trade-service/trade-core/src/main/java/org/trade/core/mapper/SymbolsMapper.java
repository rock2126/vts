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
package org.trade.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.SymbolsVO;
import org.trade.core.vo.search.SymbolsSearchVO;

import java.util.List;

/**
 * 交易品种 Mapper 接口
 *
 * @author trade
 * @since 2024-04-24
 */
public interface SymbolsMapper extends BaseMapper<SymbolsEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param symbolsSearchVO
	 * @return
	 */
	List<SymbolsPageVO> selectSymbolsPage(IPage page, SymbolsSearchVO symbolsSearchVO);

	/**
	 * 更新 subSymbol 为空
	 * @param id
	 * @return
	 */
	void updateSubSymbolNull(Long id);
}
