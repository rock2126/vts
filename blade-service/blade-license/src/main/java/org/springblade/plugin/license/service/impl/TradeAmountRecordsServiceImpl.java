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
package org.springblade.plugin.license.service.impl;

import org.springblade.plugin.license.entity.TradeAmountRecordsEntity;
import org.springblade.plugin.license.vo.TradeAmountRecordsVO;
import org.springblade.plugin.license.mapper.TradeAmountRecordsMapper;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.core.vo.CollectTradeAmountVO;

import java.util.List;

/**
 * 交易额记录表 服务实现类
 *
 * @author BladeX
 * @since 2025-02-26
 */
@Service
public class TradeAmountRecordsServiceImpl extends ServiceImpl<TradeAmountRecordsMapper, TradeAmountRecordsEntity> implements ITradeAmountRecordsService {

	@Override
	public IPage<TradeAmountRecordsVO> selectTradeAmountRecordsPage(IPage<TradeAmountRecordsVO> page, TradeAmountRecordsVO tradeAmountRecords) {
		return page.setRecords(baseMapper.selectTradeAmountRecordsPage(page, tradeAmountRecords));
	}

	/**
	 * 统计交易次数和交易额
	 * @return
	 */
	@Override
	public CollectTradeAmountVO countTradeCountOrAmount() {
		return baseMapper.countTradeCountOrAmount();
	}
}
