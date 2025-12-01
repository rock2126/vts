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
package org.trade.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.core.dto.MoneyRecordsDTO;
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.mapper.MoneyRecordsMapper;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.vo.MoneyRecordsVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 资金变更记录 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Service
public class MoneyRecordsServiceImpl extends ServiceImpl<MoneyRecordsMapper, MoneyRecordsEntity> implements IMoneyRecordsService {

	/**
	 * 资金变更记录 列表
	 *
	 * @param page
	 * @param moneyRecords
	 * @return
	 */
	@Override
	public IPage<MoneyRecordsVO> selectMoneyRecordsPage(IPage<MoneyRecordsVO> page, MoneyRecordsVO moneyRecords) {
		return page.setRecords(baseMapper.selectMoneyRecordsPage(page, moneyRecords));
	}

	@Override
	public List<MoneyRecordsVO> getUserMoneyByType(MoneyRecordsDTO moneyRecordsDTO) {
		QueryWrapper<MoneyRecordsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("user_id", moneyRecordsDTO.getUserId())
			.eq("type", moneyRecordsDTO.getType().getCode());
		List<MoneyRecordsEntity> moneyRecordsEntityList = baseMapper.selectList(queryWrapper);
		List<MoneyRecordsVO> moneyRecordsVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(moneyRecordsEntityList)) {
			moneyRecordsEntityList.forEach(moneyRecordsEntity -> {
				MoneyRecordsVO moneyRecordsVO = new MoneyRecordsVO();
				BeanUtils.copyProperties(moneyRecordsEntity, moneyRecordsVO);
				moneyRecordsVOList.add(moneyRecordsVO);
			});
		}
		return moneyRecordsVOList;
	}

}
