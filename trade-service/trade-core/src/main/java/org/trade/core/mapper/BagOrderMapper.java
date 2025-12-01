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
package org.trade.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.vo.AccountHighVO;
import org.trade.core.vo.OrderHighVO;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.search.BagOrderSearchVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 持仓订单 Mapper 接口
 *
 * @author trade
 * @since 2024-04-24
 */
public interface BagOrderMapper extends BaseMapper<BagOrderEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param bagOrderSearch
	 * @param operationId
	 * @param usableTime
	 * @return
	 */
	List<BagOrderPageVO> selectBagOrderPage(IPage page, BagOrderSearchVO bagOrderSearch, Long operationId, Date usableTime);

	/**
	 * 【全仓】查询客户有持仓的交易账号
	 * @param operationId
	 * @return
	 */
	List<AccountHighVO> crossBagOrderAccount(Long operationId);

	/**
	 * 【逐仓】查询客户有持仓的交易订单
	 * @param operationId
	 * @return
	 */
	List<OrderHighVO> isolatedBagOrderAccountOrder(Long operationId);

}
