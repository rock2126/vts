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
package org.trade.follow.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.trade.follow.entity.TradeAccountEarningEntity;
import org.trade.follow.excel.TradeAccountEarningExcel;
import org.trade.follow.mapper.TradeAccountEarningMapper;
import org.trade.follow.service.ITradeAccountEarningService;
import org.trade.follow.vo.TradeAccountEarningVO;
import org.trade.follow.vo.detail.EarningRateVO;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 交易账户收益率 服务实现类
 *
 * @author BladeX
 * @since 2024-07-22
 */
@Service
public class TradeAccountEarningServiceImpl extends ServiceImpl<TradeAccountEarningMapper, TradeAccountEarningEntity> implements ITradeAccountEarningService {

	@Override
	public IPage<TradeAccountEarningVO> selectTradeAccountEarningPage(IPage<TradeAccountEarningVO> page, TradeAccountEarningVO tradeAccountEarning) {
		return page.setRecords(baseMapper.selectTradeAccountEarningPage(page, tradeAccountEarning));
	}


	@Override
	public List<TradeAccountEarningExcel> exportTradeAccountEarning(Wrapper<TradeAccountEarningEntity> queryWrapper) {
		List<TradeAccountEarningExcel> tradeAccountEarningList = baseMapper.exportTradeAccountEarning(queryWrapper);
		//tradeAccountEarningList.forEach(tradeAccountEarning -> {
		//	tradeAccountEarning.setTypeName(DictCache.getValue(DictEnum.YES_NO, TradeAccountEarning.getType()));
		//});
		return tradeAccountEarningList;
	}

	@Override
	public List<EarningRateVO> list(Long accountId, LocalDateTime startTime, LocalDateTime endTime) {
		QueryWrapper<TradeAccountEarningEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("trade_account_id", accountId);
		queryWrapper.le(startTime != null, "date", startTime.toLocalDate());
		queryWrapper.ge(endTime != null, "date", endTime.toLocalDate());
		List<TradeAccountEarningEntity> tradeAccountEarningEntities = list(queryWrapper);
		if (CollectionUtils.isEmpty(tradeAccountEarningEntities)) {
			return Collections.emptyList();
		}
		return tradeAccountEarningEntities.stream()
			.map(entity -> {
				EarningRateVO vo = new EarningRateVO();
				vo.setDate(entity.getDate());
				vo.setEarningRate(entity.getEarningRate());
				return vo;
			})
			.collect(Collectors.toList());
	}

}
