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

import org.trade.market.entity.QuoteSourceSubAliasEntity;
import org.trade.market.vo.QuoteSourceSubAliasVO;
import org.trade.market.excel.QuoteSourceSubAliasExcel;
import org.trade.market.mapper.QuoteSourceSubAliasMapper;
import org.trade.market.service.IQuoteSourceSubAliasService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;

/**
 * 行情源订阅别名 服务实现类
 *
 * @author BladeX
 * @since 2025-04-01
 */
@Service
public class QuoteSourceSubAliasServiceImpl extends ServiceImpl<QuoteSourceSubAliasMapper, QuoteSourceSubAliasEntity> implements IQuoteSourceSubAliasService {

	@Override
	public IPage<QuoteSourceSubAliasVO> selectQuoteSourceSubAliasPage(IPage<QuoteSourceSubAliasVO> page, QuoteSourceSubAliasVO quoteSourceSubAlias) {
		return page.setRecords(baseMapper.selectQuoteSourceSubAliasPage(page, quoteSourceSubAlias));
	}


	@Override
	public List<QuoteSourceSubAliasExcel> exportQuoteSourceSubAlias(Wrapper<QuoteSourceSubAliasEntity> queryWrapper) {
		List<QuoteSourceSubAliasExcel> quoteSourceSubAliasList = baseMapper.exportQuoteSourceSubAlias(queryWrapper);
		//quoteSourceSubAliasList.forEach(quoteSourceSubAlias -> {
		//	quoteSourceSubAlias.setTypeName(DictCache.getValue(DictEnum.YES_NO, QuoteSourceSubAlias.getType()));
		//});
		return quoteSourceSubAliasList;
	}

}
