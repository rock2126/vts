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

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.alibaba.nacos.common.utils.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.payment.common.PaymentFees;
import org.trade.payment.constant.PaymentLockConstant;
import org.trade.payment.dto.DepositFillOrderAddDTO;
import org.trade.payment.dto.DepositFillOrderSearchDTO;
import org.trade.payment.dto.DepositFillOrderUpdateDTO;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.DepositFillOrderEntity;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.RechargeAddressEntity;
import org.trade.payment.enums.*;
import org.trade.payment.service.*;
import org.trade.payment.util.NumbersUtils;
import org.trade.payment.vo.*;
import org.trade.payment.excel.DepositFillOrderExcel;
import org.trade.payment.mapper.DepositFillOrderMapper;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 入金补单表 服务实现类
 *
 * @since 2024-12-12
 */
@Service
@RefreshScope
@Slf4j
public class DepositFillOrderServiceImpl extends ServiceImpl<DepositFillOrderMapper, DepositFillOrderEntity> implements IDepositFillOrderService {

	@Autowired
	private IUserClient userClient;
	@Resource
	private IDepositOrderService depositOrderService;

	@Resource
	private IAccountClient accountClient;

	@Resource
	private IChannelConfigService channelConfigService;

	@Resource
	private IExchangeRateService exchangeRateService;

	@Resource
	private IRechargeAddressService rechargeAddressService;

	@Resource
	private RedisTemplate redisTemplate;

	@Resource
	public RabbitTemplate rabbitTemplate;

	@Value("${sms.open}")
	private Boolean smsOpen;


	@Override
	public IPage<DepositFillOrderPageVO> selectDepositFillOrderPage(IPage<DepositFillOrderPageVO> page, DepositFillOrderSearchDTO depositFillOrderSearchDTO) {
		List<DepositFillOrderPageVO> ipage = baseMapper.selectDepositFillOrderPage(page, depositFillOrderSearchDTO);
		if (!CollectionUtils.isEmpty(ipage)) {
			ipage.forEach(depositFillOrderPageVO -> {
				if(null!=depositFillOrderPageVO.getExchangeRate()){
					depositFillOrderPageVO.setBaseActualAmount(depositFillOrderPageVO.getBaseReceiptAmount());
					//支付金额
					depositFillOrderPageVO.setReceiptAmount(depositFillOrderPageVO.getOrderAmount());
				}
			});
		}
		return page.setRecords(ipage);
	}


	@Override
	public List<DepositFillOrderExcel> exportDepositFillOrder(Wrapper<DepositFillOrderEntity> queryWrapper) {
		return baseMapper.exportDepositFillOrder(queryWrapper);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.CREATE_CHANNEL, param = "#depositFillOrderAddDTO.userOrderNo")
	public Boolean saveDepositFillOrder(DepositFillOrderAddDTO depositFillOrderAddDTO) {
		log.info("提交补单 orderNo={}", depositFillOrderAddDTO.getUserOrderNo());

		//校验是否存在补单记录
		QueryWrapper<DepositFillOrderEntity> queryWrapperOrder = new QueryWrapper<>();
		queryWrapperOrder.eq("user_order_no", depositFillOrderAddDTO.getUserOrderNo());
		DepositFillOrderEntity depositFillOrderEntityQuery = super.getOne(queryWrapperOrder);
		Assert.isTrue(null == depositFillOrderEntityQuery, I18nUtil.language("payment.deposit_order_error"));
		QueryWrapper<DepositOrderEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("order_no", depositFillOrderAddDTO.getUserOrderNo());
		DepositOrderEntity depositOrderEntity = depositOrderService.getOne(queryWrapper);
		Assert.notNull(depositOrderEntity, I18nUtil.language("payment.deposit_order_error"));
		//从原订单表拷贝数据到补单
		DepositFillOrderEntity depositFillOrderEntity = new DepositFillOrderEntity();
		BeanUtils.copyProperties(depositFillOrderAddDTO, depositFillOrderEntity);
		depositFillOrderEntity.setCreateTime(new Date());
		String orderNo = NumbersUtils.createUUIDNo(NumberType.BD);
		depositFillOrderEntity.setFillOrderNo(orderNo);

		ChannelConfigEntity channelConfigEntity = channelConfigService.getById(depositOrderEntity.getChannelId());
		Assert.notNull(channelConfigEntity, I18nUtil.language("payment.deposit_order_error"));
		BeanUtils.copyProperties(depositOrderEntity, depositFillOrderEntity, "id", "createTime");
		//记录原订单支付金额
		depositFillOrderEntity.setOrderAmount(depositOrderEntity.getReceiptAmount());
		//原订单金额
		depositFillOrderEntity.setBaseOrderAmount(depositOrderEntity.getBaseReceiptAmount());
		depositFillOrderEntity.setActualAmount(depositFillOrderAddDTO.getActualAmount());
		depositFillOrderEntity.setAccount(depositOrderEntity.getAccount());
		depositFillOrderEntity.setChannelName(channelConfigEntity.getChannelName());
		depositFillOrderEntity.setChannelType(channelConfigEntity.getChannelType());
		depositFillOrderEntity.setChannelRevealName(channelConfigEntity.getChannelRevealName());
		depositFillOrderEntity.setTradeAccountId(depositOrderEntity.getTradeAccountId());
		depositFillOrderEntity.setStatus(DFOrdrderSatusEnum.RECEIPT);
		depositFillOrderEntity.setReceiptTime(new Date());
		depositFillOrderEntity.setRemark(depositFillOrderAddDTO.getRemark());
		//实际金额换汇
		BigDecimal effectiveRate = depositOrderEntity.getExchangeRate().multiply(BigDecimal.valueOf(1).add(depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
		BigDecimal baseOrderAmount = depositFillOrderAddDTO.getActualAmount().divide(effectiveRate, 8, RoundingMode.DOWN);
		BigDecimal baseReceiptAmount = baseOrderAmount.subtract(PaymentFees.depositUserFee(depositOrderEntity, baseOrderAmount));
		//如果是OTC支付场景
		if(depositOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.OTC)){
			BigDecimal receiptAmount = depositOrderEntity.getReceiptAmount().setScale(2, RoundingMode.DOWN);
			BigDecimal actualAmount = depositFillOrderAddDTO.getActualAmount().setScale(2, RoundingMode.DOWN);
			if (actualAmount.compareTo(receiptAmount) == 0) {
				//值相等用原来的值,OTC场景到账金额用的订单金额
				baseReceiptAmount = depositOrderEntity.getBaseReceiptAmount();
			}
		}
		//补单后金额即到账金额
		depositFillOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
		Assert.isTrue(super.save(depositFillOrderEntity), I18nUtil.language("payment.deposit_order_error"));

		//实际支付的金额原始货币
		depositOrderEntity.setReceiptAmount(depositFillOrderAddDTO.getActualAmount());
		//订单金额是实际到用户账上的金额
		depositOrderEntity.setBaseOrderAmount(baseOrderAmount);
		BigDecimal feeBasis = depositOrderEntity.getPaymentType().getStatus().intValue() == ChanelPaymentTypeEnum.CHAIN.getStatus()
			? baseOrderAmount : baseReceiptAmount;
		BigDecimal baseHandlingFee = PaymentFees.depositUserFee(depositOrderEntity, feeBasis);
		depositOrderEntity.setBaseHandlingFee(baseHandlingFee);
		depositOrderEntity.setHandlingFee(baseHandlingFee.multiply(effectiveRate));
		depositOrderEntity.setExchangeDifferenceFee(baseOrderAmount.multiply(depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
		depositOrderEntity.setStatus(DOrdrderSatusEnum.SUCCESS);
		depositOrderEntity.setRemark(depositFillOrderAddDTO.getRemark());
		depositOrderEntity.setCertificateUrl(depositFillOrderAddDTO.getVoucherPicture());
		depositOrderEntity.setCertificateStatus(CertificateSatusEnum.SUBMIT);
		depositOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
		depositOrderEntity.setOrderAmount(depositFillOrderAddDTO.getActualAmount());
		depositOrderEntity.setReleaseStatus(ReleaseStatusEnum.IDLE.getStatus());
		//渠道收平台手续费
		depositOrderEntity.setChannelHandlingFee(PaymentFees.depositChannelFee(channelConfigEntity, depositFillOrderAddDTO.getActualAmount()));
		//更新原订单状态为成功
		Assert.isTrue(depositOrderService.updateById(depositOrderEntity), I18nUtil.language("payment.deposit_order_error"));

		if(depositOrderEntity.getPaymentType().getStatus().equals(ChanelPaymentTypeEnum.CHAIN.getStatus())){
			//释放钱包地址
			QueryWrapper<RechargeAddressEntity> queryWrapperAddress = new QueryWrapper<>();
			queryWrapperAddress.eq("status", "1");
			queryWrapperAddress.eq("address", depositOrderEntity.getAddress());
			queryWrapperAddress.eq("channel_no", depositOrderEntity.getChannelNo());
			RechargeAddressEntity rechargeAddressEntity = rechargeAddressService.getOne(queryWrapperAddress);
			if(null!=rechargeAddressEntity){
				rechargeAddressEntity.setStatus(0);
				rechargeAddressService.saveOrUpdate(rechargeAddressEntity);
			}
		}
		//限额逻辑处理
		//小于充值最低限制同时扣除手续费后为负数，扣除手续费后最终入金金额是负数：标记订单入金金额为0，并标记失败；订单备注：扣除手续费后可入金金额小于0，如有疑问请联系客服
		if(depositOrderEntity.getBaseOrderAmount().subtract(baseHandlingFee).compareTo(BigDecimal.ZERO) < 0){
			//负数置为0
			depositOrderEntity.setBaseOrderAmount(BigDecimal.ZERO);
			depositOrderEntity.setRemark("扣除手续费后可入金金额小于0，如有疑问请联系客服");
			depositOrderEntity.setStatus( DOrdrderSatusEnum.FAIL);
			Assert.isTrue(depositOrderService.updateById(depositOrderEntity), I18nUtil.language("payment.deposit_order_error"));
			depositFillOrderEntity.setRemark("扣除手续费后可入金金额小于0");
			depositFillOrderEntity.setBaseReceiptAmount(BigDecimal.ZERO);
			Assert.isTrue(super.updateById(depositFillOrderEntity), I18nUtil.language("payment.deposit_order_error"));
			return Boolean.TRUE;
		}else if (depositOrderEntity.getBaseOrderAmount().compareTo(channelConfigEntity.getSingleAmountMin()) < 0 ||
			depositOrderEntity.getBaseOrderAmount().compareTo(channelConfigEntity.getSingleAmountMax()) > 0) {
			//入金金额大于小于单笔入金限制；订单金额按实际金额修改，并标记失败；订单备注：入金金额超出限制范围，如有疑问请联系客服；
			depositOrderEntity.setStatus( DOrdrderSatusEnum.FAIL);
			depositOrderEntity.setRemark("入金金额超出限制范围，如有疑问请联系客服");
			Assert.isTrue(depositOrderService.updateById(depositOrderEntity), I18nUtil.language("payment.deposit_order_error"));
			depositFillOrderEntity.setRemark("入金金额超出限制范围");
			depositFillOrderEntity.setBaseReceiptAmount(BigDecimal.ZERO);
			Assert.isTrue(super.updateById(depositFillOrderEntity), I18nUtil.language("payment.deposit_order_error"));
			return Boolean.TRUE;
		}
		PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
		payAccountChangeVO.setType(MoneyRecordsType.DEPOSIT);
		payAccountChangeVO.setAccountId(depositOrderEntity.getTradeAccountId());
		payAccountChangeVO.setMoney(baseReceiptAmount);
		payAccountChangeVO.setRemark(depositOrderEntity.getRemark());
		payAccountChangeVO.setOrderNo(depositOrderEntity.getOrderNo());
		R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
		Assert.isTrue(booleanR != null && booleanR.isSuccess() && booleanR.getData() != null, I18nUtil.language("return.send_fail"));
		log.info("补单已入账 orderNo={}", payAccountChangeVO.getOrderNo());
		depositOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
	    sendMessage(depositOrderEntity);
		return Boolean.TRUE;
	}


	private void sendMessage(DepositOrderEntity depositOrderEntity){
		//发送活动通知
		log.debug("准备发送首充通知 orderNo={}", depositOrderEntity.getOrderNo());
		rabbitTemplate.convertAndSend(RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE, com.alibaba.fastjson.JSON.toJSONString(depositOrderEntity));

		String language = (String) redisTemplate.opsForValue().get(CacheKeys.USER_LANGUAGE_KEY + depositOrderEntity.getUserId());
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("userUid", depositOrderEntity.getAccount());
		jsonParam.put("money",depositOrderEntity.getBaseReceiptAmount());
		jsonParam.put("status",depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.SUCCESS)?I18nUtil.languageStr("crm.audit.kyc.status.suc",language):I18nUtil.language("crm.audit.kyc.status.fail",language));
		TemplateMessageVO templateMessage = new TemplateMessageVO(depositOrderEntity.getUserId(), MessagePushEnum.DEPOSIT.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateMessage));
		User user=userClient.userInfoById(depositOrderEntity.getUserId()).getData();
		if(!StringUtils.isEmpty(user.getEmail())){
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.DEPOSIT.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
			}
		}
	}


	@Override
	public Boolean updateDepositFillOrder(DepositFillOrderUpdateDTO depositFillOrderUpdateDTO) {
		DepositFillOrderEntity depositFillOrderEntity = new DepositFillOrderEntity();
		BeanUtils.copyProperties(depositFillOrderUpdateDTO, depositFillOrderEntity);
		return super.updateById(depositFillOrderEntity);
	}

}
