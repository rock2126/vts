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
package org.trade.social.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.core.entity.OrdersEntity;
import org.trade.social.entity.LeadOrdersEntity;
import org.trade.social.excel.LeadOrdersExcel;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.LeadOrdersVO;
import org.trade.social.vo.detail.HistoryOrderVO;
import org.trade.social.vo.detail.LeadBagOrderQuery;
import org.trade.social.vo.detail.LeadBagOrderVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 带单人订单 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface LeadOrdersMapper extends BaseMapper<LeadOrdersEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param leadOrders
	 * @return
	 */
	List<LeadOrdersVO> selectLeadOrdersPage(IPage page, LeadOrdersVO leadOrders);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<LeadOrdersExcel> exportLeadOrders(@Param("ew") Wrapper<LeadOrdersEntity> queryWrapper);

	List<LeadOrderVO> listOrders(@Param("leadId") Long leadId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

	List<LeadBagOrderVO> listBagOrders(IPage page, @Param("query") LeadBagOrderQuery query);

	List<HistoryOrderVO> listHistoryOrders(IPage page, @Param("leadId") Long leadId);


	/**
	 * 获取带人单交易总金额
	 *
	 * @param leadId
	 * @return
	 */
	BigDecimal getLeadTradeMarginTotal(@Param("leadId") Long leadId);


	OrdersEntity getTradeOrderById(@Param("tradeOrderId") Long tradeOrderId, @Param("status") String status, @Param("in_out") String inOut);
}
