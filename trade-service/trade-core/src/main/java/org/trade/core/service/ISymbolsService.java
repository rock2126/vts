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
package org.trade.core.service;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.SymbolAndConfAddVO;
import org.trade.core.vo.save.SymbolAndConfUpdateVO;
import org.trade.core.vo.search.SymbolsSearchVO;

import java.util.List;

/**
 * 交易品种 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface ISymbolsService extends IService<SymbolsEntity> {

	/**
	 * 根据symbol查询交易品种
	 * @param symbol
	 * @return
	 */
	SymbolsEntity getSymbol(String symbol);

	/**
	 * 新增品种和配置
	 * @param symbolAndConfAdd
	 * @return
	 */
	Boolean addSymbolAndConf(SymbolAndConfAddVO symbolAndConfAdd);

	/**
	 * 修改品种和配置
	 * @param symbolAndConfUpdate
	 * @return
	 */
	Boolean updateSymbolAndConf(SymbolAndConfUpdateVO symbolAndConfUpdate);

	/**
	 * 删除品种和配置
	 * @param id
	 * @return
	 */
	Boolean removeSymbolAndConf(Long id);

	/**
	 * 自定义分页
	 * @param page
	 * @param symbolsSearchVO
	 * @return
	 */
	IPage<SymbolsPageVO> selectSymbolsPage(IPage<SymbolsPageVO> page, SymbolsSearchVO symbolsSearchVO);

	/**
	 * 交易品种树
	 * @return
	 */
	JSONArray symbolTree();

}
