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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.payment.dto.*;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.excel.DepositOrderExcel;
import org.trade.payment.vo.*;

import java.util.List;


public interface ReceiveResourceMapper extends BaseMapper<ReceiveResource> {


	List<ReceiveResourcePageVO> selectReceiveResourcePage(IPage page, @Param("dto") ReceiveResourceQueryDTO receiveResourceQueryDTO);

	ResourceReportPageVO receiveResourceReportCount(@Param("dto") ResourceReportDTO resourceReportDTO);

	List<ResourceReportPageVO> depositOrderReviewListPage(IPage page,@Param("dto") DepositOrderReviewQueryDTO depositOrderReviewQueryDTO);
}
