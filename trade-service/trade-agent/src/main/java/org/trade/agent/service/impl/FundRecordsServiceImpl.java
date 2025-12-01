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
import org.trade.agent.entity.FundRecordsEntity;
import org.trade.agent.vo.FundRecordsVO;
import org.trade.agent.excel.FundRecordsExcel;
import org.trade.agent.mapper.FundRecordsMapper;
import org.trade.agent.service.IFundRecordsService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import java.util.List;

/**
 * 资金出入金记录表 服务实现类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Service
@Slf4j
public class FundRecordsServiceImpl extends ServiceImpl<FundRecordsMapper, FundRecordsEntity> implements IFundRecordsService {

	@Override
	public IPage<FundRecordsVO> selectFundRecordsPage(IPage<FundRecordsVO> page, FundRecordsVO fundRecords) {
		return page.setRecords(baseMapper.selectFundRecordsPage(page, fundRecords));
	}


	@Override
	public List<FundRecordsExcel> exportFundRecords(Wrapper<FundRecordsEntity> queryWrapper) {
		List<FundRecordsExcel> fundRecordsList = baseMapper.exportFundRecords(queryWrapper);
		return fundRecordsList;
	}

}
