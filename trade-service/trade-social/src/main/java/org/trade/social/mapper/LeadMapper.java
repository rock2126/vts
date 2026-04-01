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

import org.trade.core.entity.BagOrderEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.vo.LeadOrderVO;
import org.trade.social.vo.LeadVO;
import org.trade.social.excel.LeadExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.social.vo.admin.LeadProjectQuery;
import org.trade.social.vo.admin.LeadProjectVO;
import org.trade.social.vo.detail.TradeAccountVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 带单人 Mapper 接口
 *
 * @author BladeX
 * @since 2024-07-15
 */
public interface LeadMapper extends BaseMapper<LeadEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param lead
	 * @return
	 */
	List<LeadVO> selectLeadPage(IPage page, LeadVO lead);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<LeadExcel> exportLead(@Param("ew") Wrapper<LeadEntity> queryWrapper);


	Integer getBagOrderCount(Long tradeAccountId);

	TradeAccountVO getTradeAccount(@Param("tradeAccountId") Long tradeAccountId, @Param("clientId") Long clientId, @Param("accountGroupId") Long accountGroupId);

	List<BagOrderEntity> listBagOrderList(@Param("tradeAccountId") Long tradeAccountId);

	List<LeadProjectVO> listLeadProject(IPage page,@Param("query") LeadProjectQuery query);

}
