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
package org.trade.payment.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.trade.payment.entity.ExchangeRateLogEntity;
import org.trade.payment.vo.ExchangeRateLogVO;
import org.trade.payment.excel.ExchangeRateLogExcel;
import org.trade.payment.mapper.ExchangeRateLogMapper;
import org.trade.payment.service.IExchangeRateLogService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;
import java.util.List;

/**
 * 汇率日志表 服务实现类
 *
 * @author BladeX
 * @since 2024-12-12
 */
@Service
public class ExchangeRateLogServiceImpl extends ServiceImpl<ExchangeRateLogMapper, ExchangeRateLogEntity> implements IExchangeRateLogService {

	@Override
	public IPage<ExchangeRateLogVO> selectExchangeRateLogPage(IPage<ExchangeRateLogVO> page, ExchangeRateLogVO exchangeRateLog) {
		return page.setRecords(baseMapper.selectExchangeRateLogPage(page, exchangeRateLog));
	}


	@Override
	public List<ExchangeRateLogExcel> exportExchangeRateLog(Wrapper<ExchangeRateLogEntity> queryWrapper) {
		List<ExchangeRateLogExcel> exchangeRateLogList = baseMapper.exportExchangeRateLog(queryWrapper);
		//exchangeRateLogList.forEach(exchangeRateLog -> {
		//	exchangeRateLog.setTypeName(DictCache.getValue(DictEnum.YES_NO, ExchangeRateLog.getType()));
		//});
		return exchangeRateLogList;
	}

}
