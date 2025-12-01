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
package org.trade.agent.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.trade.agent.entity.AgentTradeSymbolsEntity;
import org.trade.agent.vo.AgentTradeSymbolsVO;
import org.trade.agent.excel.TradeSymbolsExcel;
import org.trade.agent.mapper.TradeSymbolsMapper;
import org.trade.agent.service.ITradeSymbolsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import java.util.List;

/**
 * 交易品种 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class TradeSymbolsServiceImpl extends ServiceImpl<TradeSymbolsMapper, AgentTradeSymbolsEntity> implements ITradeSymbolsService {

	@Override
	public IPage<AgentTradeSymbolsVO> selectTradeSymbolsPage(IPage<AgentTradeSymbolsVO> page, AgentTradeSymbolsVO tradeSymbols) {
		return page.setRecords(baseMapper.selectTradeSymbolsPage(page, tradeSymbols));
	}


	@Override
	public List<TradeSymbolsExcel> exportTradeSymbols(Wrapper<AgentTradeSymbolsEntity> queryWrapper) {
		List<TradeSymbolsExcel> tradeSymbolsList = baseMapper.exportTradeSymbols(queryWrapper);
		//tradeSymbolsList.forEach(tradeSymbols -> {
		//	tradeSymbols.setTypeName(DictCache.getValue(DictEnum.YES_NO, TradeSymbols.getType()));
		//});
		return tradeSymbolsList;
	}

}
