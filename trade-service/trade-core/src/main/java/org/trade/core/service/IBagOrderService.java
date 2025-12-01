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
import com.xxl.job.core.biz.model.ReturnT;
import org.trade.core.dto.BagOrderCreateDTO;
import org.trade.core.dto.SymbolConfDTO;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.vo.AccountHighVO;
import org.trade.core.vo.OrderHighVO;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.search.BagOrderSearchVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 持仓订单 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface IBagOrderService extends IService<BagOrderEntity> {

	/**
	 * 持仓订单 列表
	 *
	 * @param page
	 * @param bagOrderSearch
	 * @return
	 */
	IPage<BagOrderPageVO> selectBagOrderPage(IPage<BagOrderPageVO> page, BagOrderSearchVO bagOrderSearch);

	/**
	 * 订单追加保证金
	 * @param bagOrderId
	 * @param tradeAccountId
	 * @param addMargin
	 * @return
	 */
	Boolean addMarginLock(Long bagOrderId, Long tradeAccountId, BigDecimal addMargin);

	/**
	 * 订单提取保证金
	 * @param bagOrderId
	 * @param tradeAccountId
	 * @param extractMargin
	 * @return
	 */
	Boolean extractMarginLock(Long bagOrderId, Long tradeAccountId, BigDecimal extractMargin);

	/**
	 * 记录库存费
	 * @param bagOrderId
	 * @param tradeAccountId
	 */
	void recordInventoryFeesLock(Long bagOrderId, Long tradeAccountId);

	/**
	 * 【全仓】查询客户高危交易账号
	 * @return
	 */
	List<AccountHighVO> crossHighAccount();

	/**
	 * 【逐仓】查询客户高危交易订单
	 * @return
	 */
	List<OrderHighVO> isolatedHighAccountOrder();

	/**
	 * 更新Redis持仓单数据
	 * @param bagOrderId
	 * @param tradeAccountId
	 */
	void updateRedisBagOrder(Long bagOrderId, Long tradeAccountId);

}
