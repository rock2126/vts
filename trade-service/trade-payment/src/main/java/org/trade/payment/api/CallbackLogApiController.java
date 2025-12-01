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
package org.trade.payment.api;

import com.alibaba.fastjson2.JSON;
import com.cregis.core.util.SignUtil;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import com.xxl.job.core.biz.model.ReturnT;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.WsMsg;
import org.springblade.common.vo.WsMsgVO;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.payment.common.IWsMsgTypeService;
import org.trade.payment.common.PaymentMessageService;
import org.trade.payment.conf.YmlConfig;
import org.trade.payment.context.MessageSaveResult;
import org.trade.payment.dto.CallbackRechargeLogDTO;
import org.trade.payment.dto.CallbackWithdrawalLogDTO;
import org.trade.payment.dto.PushDTO;
import org.trade.payment.enums.PaymentChannelCode;
import org.trade.payment.enums.callback.PaymentMessageType;
import org.trade.payment.job.DepositOrderJobHandler;
import org.trade.payment.util.IpUtils;
import org.trade.payment.vo.VoToMapConverter;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import org.trade.payment.constant.PaymentLockConstant;

/**
 * 充提提币订单回调日志表 控制器
 *
 * @author sam
 * @since 2024-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/callbackLog")
@Api(value = "充值提币回调日志", tags = "充值提币回调日志")
@Slf4j
public class CallbackLogApiController extends BladeController {


	private final PaymentMessageService paymentMessageService;

	private final VoToMapConverter voToMapConverter;

	private final YmlConfig ymlConfig;

	@Resource
	private DepositOrderJobHandler depositOrderJobHandler;

	private final static String SUCCESS = "success";

	private final static String ERROR = "error";

	@Resource
	private IWsMsgTypeService wsMsgTypeService;


	@PostMapping("/withdrawal")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "提币回调", notes = "传入callbackWithdrawalLogVO")
	@RedisLock(value = PaymentLockConstant.WITHDARWAL_LOCK, param = "#callbackWithdrawalLogDTO.third_party_id")
	public String withdrawal(@RequestBody CallbackWithdrawalLogDTO callbackWithdrawalLogDTO, HttpServletRequest request) {
		log.info("验签前充值回调报文={}",JSON.toJSONString(callbackWithdrawalLogDTO));
		String apiKey = request.getParameter("apiKey");
		//地址白名单
		String ipAddress = IpUtils.getClientIp(request);
		Map<String, Object> paramsMap = voToMapConverter.convertToMap(callbackWithdrawalLogDTO);
		paramsMap.remove("sign");
		String sign = SignUtil.doSign(paramsMap, apiKey);
		if (!sign.equals(callbackWithdrawalLogDTO.getSign()) || !ymlConfig.getChannelIpAddress().equals(ipAddress)) {
			return ERROR;
		}
		MessageSaveResult messageSaveResult = paymentMessageService.dealMessage(PaymentChannelCode.CREGIS,
			PaymentMessageType.CREGIS_WITHDRAWAL, JSON.toJSONString(callbackWithdrawalLogDTO));
		return SUCCESS;
	}

	@PostMapping("/recharge")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "充值地址回调", notes = "传入callbackRechargeLogDTO")
	@RedisLock(value = PaymentLockConstant.RECHARGE_LOCK, param = "#callbackRechargeLogDTO.txid")
	public String recharge(@RequestBody CallbackRechargeLogDTO callbackRechargeLogDTO, HttpServletRequest request) {
		log.info("验签前提现回调报文={}",JSON.toJSONString(callbackRechargeLogDTO));
		//apikey拼在回调地址中，因为现在是支持多钱包，用不同钱包的APIKEY
		String apiKey = request.getParameter("apiKey");
		String ipAddress = IpUtils.getClientIp(request);
		Map<String, Object> paramsMap = voToMapConverter.convertToMap(callbackRechargeLogDTO);
		paramsMap.remove("sign");
		String sign = SignUtil.doSign(paramsMap, apiKey);
		//地址白名单
		if (!sign.equals(callbackRechargeLogDTO.getSign()) || !ymlConfig.getChannelIpAddress().equals(ipAddress)) {
			return ERROR;
		}
		MessageSaveResult messageSaveResult = paymentMessageService.dealMessage(PaymentChannelCode.CREGIS,
			PaymentMessageType.CREGIS_RECHARGE, JSON.toJSONString(callbackRechargeLogDTO));
		return SUCCESS;
	}


	@PostMapping("/test")
	public R test() throws Exception {
		ReturnT<String> xx = depositOrderJobHandler.updateOrdertatus(null);
		return R.status(true);
	}

	@PostMapping("/push")
	public R push(@RequestBody PushDTO pushDTO) {
		WsMsgVO wsMsgVO = new WsMsgVO();
		wsMsgVO.setUserId(AuthUtil.getUserId());
		Map<String, Object> result = new HashMap<>();
		result.put("status", pushDTO.getStatus());
		result.put("orderNo",pushDTO.getOrderNo());
		wsMsgVO.setData(JSON.toJSONString(result));
		wsMsgVO.setMsgType(WsMsg.DEPOSIT);
		wsMsgTypeService.sendMsgTypeMQTT(wsMsgVO);
		return R.status(true);
	}



}
