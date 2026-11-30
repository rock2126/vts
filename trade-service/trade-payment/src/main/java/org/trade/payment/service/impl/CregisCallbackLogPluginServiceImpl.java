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

import jakarta.annotation.Resource;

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

	@Resource
	private org.trade.payment.service.CallbackInboxService callbackInboxService;


	@Override
	public MessageSaveResult parseAndSaveMessage(String messageType, String dataBody) {
        CallbackLogEntity callbackLogEntity = callbackInboxService.receive(messageType, dataBody);
        MessageSaveResult messageSaveResult = new MessageSaveResult();
        messageSaveResult.setCallbackLogEntity(callbackLogEntity);
        messageSaveResult.setSuccess(true);
		return messageSaveResult;
	}


	@Override
	@org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
	public void handle(CallbackLogEntity callbackLogEntity) {
        CallbackLogEntity stored = super.getOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CallbackLogEntity>()
            .eq("id", callbackLogEntity.getId()).last("FOR UPDATE"));
        if (stored.getStatus() != null && stored.getStatus() == 2) return;
        if (stored.getCallbackType() == 1) {
            depositOrderService.depositOrderHandler(JSONUtil.toBean(stored.getDataBody(), CallbackRechargeLogDTO.class));
        } else if (stored.getCallbackType() == 2) {
            withdrawalOrderService.withdrawalOrderHandler(JSONUtil.toBean(stored.getDataBody(), CallbackWithdrawalLogDTO.class));
        } else {
            throw new IllegalArgumentException("不支持的支付回调类型");
        }
        stored.setStatus(2);
        stored.setUpdateTime(new java.util.Date());
        if (!super.updateById(stored)) throw new IllegalStateException("回调状态保存失败");
	}
}
