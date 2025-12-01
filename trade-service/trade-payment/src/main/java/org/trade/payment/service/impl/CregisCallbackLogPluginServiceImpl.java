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
package org.trade.payment.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.trade.payment.common.PaymentMessagePluginService;
import org.trade.payment.context.MessageSaveResult;
import org.trade.payment.dto.CallbackRechargeLogDTO;
import org.trade.payment.dto.CallbackWithdrawalLogDTO;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.enums.callback.PaymentMessageType;
import org.trade.payment.mapper.CallbackLogMapper;
import org.trade.payment.service.IDepositOrderService;
import org.trade.payment.service.IWithdrawalOrderService;

import javax.annotation.Resource;

/**
 * 充提提币订单回调日志表 服务实现类
 *
 * @author sam
 * @since 2024-12-12
 */
@Service
@Slf4j
public class CregisCallbackLogPluginServiceImpl extends ServiceImpl<CallbackLogMapper, CallbackLogEntity> implements PaymentMessagePluginService {



	@Resource
	private IWithdrawalOrderService withdrawalOrderService;

	@Resource
	private IDepositOrderService depositOrderService;


	@Override
	public MessageSaveResult parseAndSaveMessage(String messageType, String dataBody) {
		CallbackLogEntity callbackLogEntity = new CallbackLogEntity();
		MessageSaveResult messageSaveResult = new MessageSaveResult();
		if (PaymentMessageType.CREGIS_RECHARGE.getCode().equals(messageType)) {
			//以下是充币流程处理
			callbackLogEntity.setCallbackType(1);
			//数据转换
			CallbackRechargeLogDTO cllbackRechargeLogVO = JSONUtil.toBean(dataBody, CallbackRechargeLogDTO.class);
			//调用充值服务处理流程
			depositOrderService.depositOrderHandler(cllbackRechargeLogVO);
		} else if (PaymentMessageType.CREGIS_WITHDRAWAL.getCode().equals(messageType)) {
			//以下是提币逻辑处理
			callbackLogEntity.setCallbackType(2);
			//数据转换
			CallbackWithdrawalLogDTO callbackWithdrawalLogDTO = JSONUtil.toBean(dataBody, CallbackWithdrawalLogDTO.class);
			//提币流程处理
			withdrawalOrderService.withdrawalOrderHandler(callbackWithdrawalLogDTO);
		}
		// 组装数据并返回结果
		callbackLogEntity.setDataBody(dataBody);
		messageSaveResult.setCallbackLogEntity(callbackLogEntity);
		messageSaveResult.setSuccess(true);
		super.save(callbackLogEntity);
		return messageSaveResult;
	}


	@Override
	public void handle(CallbackLogEntity callbackLogEntity) {
		callbackLogEntity.setStatus(2);
		super.updateById(callbackLogEntity);
	}
}
