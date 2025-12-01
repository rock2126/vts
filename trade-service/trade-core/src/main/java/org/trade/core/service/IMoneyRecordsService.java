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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.dto.MoneyRecordsDTO;
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.vo.MoneyRecordsVO;

import java.util.List;

/**
 * 资金变更记录 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface IMoneyRecordsService extends IService<MoneyRecordsEntity> {

	/**
	 * 资金变更记录 列表
	 *
	 * @param page
	 * @param moneyRecords
	 * @return
	 */
	IPage<MoneyRecordsVO> selectMoneyRecordsPage(IPage<MoneyRecordsVO> page, MoneyRecordsVO moneyRecords);

	List<MoneyRecordsVO> getUserMoneyByType(MoneyRecordsDTO moneyRecordsDTO);
}
