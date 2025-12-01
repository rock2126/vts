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
package org.trade.payment.mapper;

import org.trade.payment.entity.ExchangeRateLogEntity;
import org.trade.payment.vo.ExchangeRateLogVO;
import org.trade.payment.excel.ExchangeRateLogExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 汇率日志表 Mapper 接口
 *
 * @author BladeX
 * @since 2024-12-12
 */
public interface ExchangeRateLogMapper extends BaseMapper<ExchangeRateLogEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param exchangeRateLog
	 * @return
	 */
	List<ExchangeRateLogVO> selectExchangeRateLogPage(IPage page, ExchangeRateLogVO exchangeRateLog);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ExchangeRateLogExcel> exportExchangeRateLog(@Param("ew") Wrapper<ExchangeRateLogEntity> queryWrapper);

}
