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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.entity.*;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.core.enums.TradeDirection;
import org.trade.core.enums.WsOrderSyncType;
import org.trade.core.vo.detail.BagOrderDetailVO;
import org.trade.core.vo.page.OrdersPageVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderEditVO;
import org.trade.core.vo.save.StopProfitLossVO;
import org.trade.core.vo.search.OrdersSearchVO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface IOrdersService extends IService<OrdersEntity> {

	/**
	 * 订单全部详情
	 * @param id
	 * @return
	 */
	BagOrderDetailVO allDetail(Long id);

	/**
	 * 计算新订单保证金
	 * @param orderCreate
	 * @return
	 */
	BigDecimal newOrderMargin(OrderCreateVO orderCreate);

	/**
	 * 限价单
	 * @param orderCreate
	 * @return
	 */
	OrdersEntity limitOrderLock(OrderCreateVO orderCreate);

	/**
	 * 市价单
	 * @param orderCreate
	 * @return
	 */
	OrdersEntity marketOrderLock(OrderCreateVO orderCreate);

	/**
	 * 成交订单
	 * @param orderId
	 * @param tradeAccountId
	 * @param priceData
	 * @return
	 */
	void tradeOrderLock(Long orderId, Long tradeAccountId, JSONObject priceData);

	/**
	 * 创建止盈止损单 异步
	 * @param tradeAccountId
	 * @param accountGroupId
	 * @param bagOrderId
	 * @param symbol
	 * @param takeProfit
	 * @param stopLoss
	 * @param bagOrderVolume
	 * @param bagOrderDirection
	 * @param bagOrderStatus
	 * @param isEdit
	 * @return
	 */
	Boolean takeProfitOrStopLoss(Long tradeAccountId, Long accountGroupId, Long bagOrderId, String symbol,
								 BigDecimal takeProfit, BigDecimal stopLoss, BigDecimal bagOrderVolume,
								 TradeDirection bagOrderDirection, BagOrderStatus bagOrderStatus, Boolean isEdit);

	/**
	 * 委托单 列表
	 * @param page
	 * @param ordersSearch
	 * @return
	 */
	IPage<OrdersPageVO> selectOrdersPage(IPage<OrdersPageVO> page, OrdersSearchVO ordersSearch);

	/**
	 * 取消委托单
	 * @param id
	 * @param tradeAccountId
	 * @param orderStatus
	 * @param expirationTime
	 * @param remark
	 * @return
	 */
	Boolean orderCancelLock(Long id, Long tradeAccountId, OrderStatus orderStatus, Date expirationTime, String remark);

	/**
	 * 委托订单修改
	 * @param orderEdit
	 * @param tradeAccountId
	 * @return
	 */
	Boolean orderEditLock(OrderEditVO orderEdit, Long tradeAccountId);

	/**
	 * 修改持仓单止盈止损
	 * @param stopProfitLossVO
	 * @param tradeAccountId
	 * @return
	 */
	Boolean editStopProfitLossLock(StopProfitLossVO stopProfitLossVO, Long tradeAccountId);

	/**
	 * 更新Redis委托单数据
	 * @param orderId
	 * @param tradeAccountId
	 */
	void updateRedisOrder(Long orderId, Long tradeAccountId);
}
