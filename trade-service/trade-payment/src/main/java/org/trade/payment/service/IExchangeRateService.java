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
package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.dto.ExchangeRateAddDTO;
import org.trade.payment.dto.ExchangeRateUpdateDTO;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.vo.ExchangeRateVO;
import org.trade.payment.excel.ExchangeRateExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 汇率管理表 服务类
 *
 * @author sam
 * @since 2024-12-12
 */
public interface IExchangeRateService extends IService<ExchangeRateEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param exchangeRate
	 * @return
	 */
	IPage<ExchangeRateVO> selectExchangeRatePage(IPage<ExchangeRateVO> page, ExchangeRateVO exchangeRate);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ExchangeRateExcel> exportExchangeRate(Wrapper<ExchangeRateEntity> queryWrapper);

    Boolean saveExchangeRate(ExchangeRateAddDTO exchangeRateAddDTO);

	Boolean updateExchangeRate(ExchangeRateUpdateDTO exchangeRateUpdateDTO);

	Boolean deleteLogic(Long id);

	List<ExchangeRateVO> symbolTypeList();
}
