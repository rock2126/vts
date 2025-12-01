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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.dto.*;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.excel.DepositOrderExcel;
import org.trade.payment.vo.*;

import java.util.List;
import java.util.Set;


public interface IReceiveResourceService extends IService<ReceiveResource> {

	IPage<ReceiveResourcePageVO> receiveResourceListPage(IPage<ReceiveResourcePageVO> page, ReceiveResourceQueryDTO receiveResourceQueryDTO);

	Boolean saveReceiveResource(ReceiveResourceAddDTO receiveResourceAddDTO);

	Boolean updateReceiveResource(ReceiveResourceUpdateDTO receiveResourceUpdateDTO);

	Boolean operation(ReceiveResourceOperationDTO receiveResourceOperationDTO);

	List<ReceiveResource> getByChannelId(Long channelId, Set<Long> ids);

	List<PaymentVO> paymentTypeList();

	Boolean releaseResources(DepositOrderEntity depositOrderEntity);

}
