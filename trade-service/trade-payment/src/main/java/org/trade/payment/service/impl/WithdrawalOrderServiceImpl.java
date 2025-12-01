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
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cregis.core.client.CregisClient;
import com.cregis.core.model.AddressLegal;
import com.cregis.core.model.Payout;
import com.cregis.core.model.Result;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.ISysClient;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.IAccountGroupClient;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.vo.UserDetailVO;
import org.trade.operation.vo.OperationChannelRelayionVO;
import org.trade.payment.constant.KeyConstant;
import org.trade.payment.constant.MockConstant;
import org.trade.payment.constant.PaymentLockConstant;
import org.trade.payment.dto.*;
import org.trade.payment.entity.*;
import org.trade.crm.feign.IClient;
import org.trade.payment.enums.*;
import org.trade.payment.excel.WithdrawalOrderExcel;
import org.trade.operation.feign.IOperationChannelClient;
import org.trade.payment.mapper.WithdrawalOrderMapper;
import org.trade.payment.service.*;
import org.trade.payment.util.NumbersUtils;
import org.trade.payment.vo.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 出金订单管理表 服务实现类
 *
 * @author sam
 * @since 2024-12-11
 */
@Service
@Slf4j
@RefreshScope
public class WithdrawalOrderServiceImpl extends ServiceImpl<WithdrawalOrderMapper, WithdrawalOrderEntity> implements IWithdrawalOrderService {

	@Autowired
	private CregisClient cregisClient;

	@Value("${callback.withdrawal.uri}")
	private String callBackUrl;

	@Resource
	private IChannelConfigService channelConfigService;

	@Resource
	private IExchangeRateService exchangeRateService;

	@Resource
	private IUserClient userClient;

	@Resource
	private IWithdrawalAddressService withdrawalAddressService;

	@Resource
	private ISysClient sysClient;
	@Resource
	private IDepositOrderService depositOrderService;

	@Resource
	private IWithdrawalBankService withdrawalBankService;

	@Resource
	private RabbitTemplate rabbitTemplate;


	@Resource
	private IClient clientService;

	@Resource
	private RedisTemplate redisTemplate;

	@Resource
	private IAccountClient accountClient;

	@Resource
	private IAccountGroupClient accountGroupClient;

	@Resource
	private IOperationChannelClient operationChannelClient;

	@Value("${sms.open}")
	private Boolean smsOpen;


	@Override
	public List<WithdrawalOrderExcel> exportWithdrawalOrder(Wrapper<WithdrawalOrderEntity> queryWrapper) {
		List<WithdrawalOrderExcel> withdrawalOrderList = baseMapper.exportWithdrawalOrder(queryWrapper);
		withdrawalOrderList.forEach(withdrawalOrder -> {
			///withdrawalOrder.setTypeName(DictCache.getValue(DictEnum.YES_NO, WithdrawalOrder.getType()));
		});
		return withdrawalOrderList;
	}

	/**
	 * 该方法有分布式事务问题，后续优化
	 *
	 * @param withdrawalOrderAddDTO
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.CREATE_WITHDRWAL_ORDER, param = "#withdrawalOrderAddDTO.tradeAccountId")
	public WithdrawalOrderResultVO createWithdrawalOrder(WithdrawalOrderAddDTO withdrawalOrderAddDTO) {
		log.info("提币出金入参={},{}", JSON.toJSON(withdrawalOrderAddDTO), AuthUtil.getUserId());
		R<AccountEntity> accountEntityR = accountClient.getAccount(withdrawalOrderAddDTO.getTradeAccountId());
		//校验是否是自己的交易账户ID
		if (!accountEntityR.getData().getClientId().equals(AuthUtil.getUserId())) {
			throw new IllegalArgumentException("帳號異常,請重新登入");
		}
		//KYC认证判断
		R<ClientEntity> clientEntityR = clientService.getClientInfo(AuthUtil.getUserId());
		Assert.isTrue(clientEntityR.getData() != null || clientEntityR.getData().getIsKycAuth() && clientEntityR.getData().getIsBaseAuth(), I18nUtil.language("payment.keyc_error"));
		//调用账号密码校验接口
		PasswordSubmitVO passwordSubmitVO = new PasswordSubmitVO();
		passwordSubmitVO.setUserId(AuthUtil.getUserId());
		passwordSubmitVO.setPassword(withdrawalOrderAddDTO.getPassword());
		R<Boolean> r = userClient.validatePassword(passwordSubmitVO);
		Assert.isTrue(r.getData(), I18nUtil.language("payment.password_error"));
		//获取渠道信息
		ChannelConfigEntity channelConfigEntity = channelConfigService.getById(withdrawalOrderAddDTO.getChannelId());
		Assert.isTrue(null != channelConfigEntity || channelConfigEntity.getStatus().getStatus().intValue() ==
			ChannelStatusEnum.OPEN.getStatus().intValue(), I18nUtil.language("validate.not_null"));

		//校验手机验证码
		R<User> userR = userClient.userInfoById(AuthUtil.getUserId());

		log.info("请求用户信息结果={}", JSON.toJSON(userR));

		R<String> paramValue = sysClient.getParamValue("trade.recharge");
		String codeType=paramValue.getData();
		Integer validateCode=0;
		if(codeType.equals("EMAIL")){
			validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + userR.getData().getEmail());
		}else{
			validateCode = (Integer) redisTemplate.opsForValue().get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + userR.getData().getPhone());
		}
		Integer inputPhone = Integer.valueOf(withdrawalOrderAddDTO.getPhoneCode());
		log.info("查到的手机号{},验证码={},交易账号={},用户ID={}", userR.getData().getPhone(), validateCode, withdrawalOrderAddDTO.getTradeAccountId(), AuthUtil.getUserId());
		Assert.isTrue(!StringUtils.isEmpty(validateCode), I18nUtil.language("payment.code_error"));
		Assert.isTrue(inputPhone.equals(validateCode) || ((!smsOpen) && inputPhone.equals(MockConstant.MOCK_CODE)),
			I18nUtil.language("payment.phone_verification_code_error"));
		//获取汇率
		ExchangeRateEntity exchangeRateEntity = exchangeRateService.getById(channelConfigEntity.getExchangeRateId());
		//临时性使用，后续订单号生成使用数据库号段或者美团leaf改进的雪花分片算法实现
		String orderNo = NumbersUtils.createUUIDNo(NumberType.W);
		WithdrawalOrderEntity withdrawalOrderEntity = new WithdrawalOrderEntity();
		withdrawalOrderEntity.setCreateTime(new Date());
		BeanUtils.copyProperties(withdrawalOrderAddDTO, withdrawalOrderEntity);
		withdrawalOrderEntity.setOrderNo(orderNo);
		withdrawalOrderEntity.setPaymentType(channelConfigEntity.getPaymentType());
		//转法币金额
		withdrawalOrderEntity.setOrderAmount(withdrawalOrderAddDTO.getBaseOrderAmount().multiply(exchangeRateEntity.getExchangeRatio()));
		withdrawalOrderEntity.setStatus(WOrdrderSatusEnum.WAIT);
		withdrawalOrderEntity.setSymbol(channelConfigEntity.getSymbol());
		withdrawalOrderEntity.setChannelExchangeRate(channelConfigEntity.getChannelExchangeRate());
		withdrawalOrderEntity.setBaseCurrency(channelConfigEntity.getBaseCurrency());
		withdrawalOrderEntity.setChannelName(channelConfigEntity.getChannelName());
		withdrawalOrderEntity.setChannelType(channelConfigEntity.getChannelType());
		withdrawalOrderEntity.setAccount(AuthUtil.getUserAccount());
		withdrawalOrderEntity.setTradeAccountId(withdrawalOrderAddDTO.getTradeAccountId());
		withdrawalOrderEntity.setUserId(AuthUtil.getUserId());
		withdrawalOrderEntity.setChannelRevealName(channelConfigEntity.getChannelRevealName());
		R<String> stringR = accountGroupClient.getAccountGroup(accountEntityR.getData().getAccountGroupId());
		AccountGroupEntity accountGroupEntity = JSON.parseObject(stringR.getData(), AccountGroupEntity.class);
		withdrawalOrderEntity.setGroupCode(accountGroupEntity.getGroupCode());
		withdrawalOrderEntity.setGroupName(accountGroupEntity.getGroupName());
		withdrawalOrderEntity.setExchangeRate(exchangeRateEntity.getExchangeRatio());
		R<ClientEntity> entityR = clientService.getClientInfo(AuthUtil.getUserId());
		withdrawalOrderEntity.setUserName(entityR.getData().getLastName() + entityR.getData().getFirstName());
		withdrawalOrderEntity.setChannelNo(channelConfigEntity.getChannelNo());
		withdrawalOrderEntity.setChannelNoValue(channelConfigEntity.getChannelNoValue());
		withdrawalOrderEntity.setExchangeDifferencePercentage(channelConfigEntity.getUserExchangeDifferencePercentage());
		//换汇含汇差
		BigDecimal exchangeRate = exchangeRateEntity.getExchangeRatio().multiply(BigDecimal.valueOf(1).subtract(null != channelConfigEntity.getUserExchangeDifferencePercentage() ? channelConfigEntity.getUserExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
		if (ChanelPaymentTypeEnum.CHAIN.equals(channelConfigEntity.getPaymentType())) {
			BigDecimal baseOrderAmount = withdrawalOrderAddDTO.getBaseOrderAmount();
			BigDecimal baseHandlingFee = getBaseHandlingFee(channelConfigEntity, withdrawalOrderAddDTO.getBaseOrderAmount());
			withdrawalOrderEntity.setBaseHandlingFee(baseHandlingFee);
			//转法币手续费
			BigDecimal handlingFee = baseHandlingFee.multiply(exchangeRate).setScale(8, RoundingMode.DOWN);
			withdrawalOrderEntity.setHandlingFee(handlingFee);
			//渠道到账金额计价金额转渠道法币
			BigDecimal orderAmount = baseOrderAmount.multiply(exchangeRate.setScale(8, RoundingMode.DOWN));
			//汇差收取金额计价单位
			BigDecimal exchangeDifferenceFee = channelConfigEntity.getUserExchangeDifferencePercentage().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN);
			//汇差收取费用USD
			withdrawalOrderEntity.setOrderAmount(orderAmount);
			withdrawalOrderEntity.setExchangeDifferenceFee(exchangeDifferenceFee);
			//实际到账法币金额（基准货币转)
			BigDecimal receiptAmount = getReceiptAmount(exchangeRateEntity, channelConfigEntity, withdrawalOrderAddDTO.getBaseOrderAmount());
			//到账金额USD不需要换汇
			BigDecimal baseReceiptAmount = withdrawalOrderAddDTO.getBaseOrderAmount().subtract(baseHandlingFee);
			withdrawalOrderEntity.setReceiptAmount(receiptAmount);
			withdrawalOrderEntity.setBaseReceiptAmount(baseReceiptAmount);

			//渠道手续费=客户到账金额换汇USDT
			withdrawalOrderEntity.setChannelHandlingFee(getChannelHandlingFee(channelConfigEntity,receiptAmount));
			withdrawalOrderEntity.setChannelExchangeRate(channelConfigEntity.getChannelExchangeRate());
			//提币地址校验
			Result<AddressLegal> result = cregisClient.addressLegal(channelConfigEntity.getChannelApiUrl(), channelConfigEntity.getChannelMenchantNo(), channelConfigEntity.getChannelApiKey(), channelConfigEntity.getChannelNoValue(), withdrawalOrderAddDTO.getAddress());
			Assert.isTrue(result.getData().getResult(), I18nUtil.language("payment.address_error"));
			//更新提币地址库
			WithdrawalAddressEntity withdrawalAddressEntity = new WithdrawalAddressEntity();
			BeanUtils.copyProperties(withdrawalOrderAddDTO, withdrawalAddressEntity);
			withdrawalAddressEntity.setChannelName(channelConfigEntity.getChannelNo());
			withdrawalAddressEntity.setSymbol(channelConfigEntity.getSymbol());
			withdrawalAddressEntity.setCreateTime(new Date());
			withdrawalAddressEntity.setChannelId(channelConfigEntity.getId());
			withdrawalAddressEntity.setAddress(withdrawalOrderAddDTO.getAddress());
			//查询不存在则新增
			QueryWrapper<WithdrawalAddressEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("user_id", withdrawalAddressEntity.getUserId());
			queryWrapper.eq("address", withdrawalAddressEntity.getAddress());
			WithdrawalAddressEntity withdrawalAddressEntityQry = withdrawalAddressService.getOne(queryWrapper);
			if (withdrawalAddressEntityQry == null) {
				withdrawalAddressService.saveOrUpdate(withdrawalAddressEntity);
			}
		} else if (ChanelPaymentTypeEnum.OTC.equals(channelConfigEntity.getPaymentType())) {
			withdrawalOrderEntity.setBankName(withdrawalOrderAddDTO.getBankName());
			withdrawalOrderEntity.setAddress(withdrawalOrderAddDTO.getBankCard());
			//出入金大小限制校验
			boolean isInRange = channelConfigEntity.getSingleAmountMax().compareTo(withdrawalOrderAddDTO.getBaseOrderAmount()) >= 0 && channelConfigEntity.getSingleAmountMin().compareTo(withdrawalOrderAddDTO.getBaseOrderAmount()) <= 0;
			Assert.isTrue(isInRange, I18nUtil.language("payment.d.limit"));
			BigDecimal baseOrderAmount = withdrawalOrderAddDTO.getBaseOrderAmount();
			BigDecimal baseHandlingFee = getBaseHandlingFee(channelConfigEntity, withdrawalOrderAddDTO.getBaseOrderAmount());
			withdrawalOrderEntity.setBaseHandlingFee(baseHandlingFee);
			//转法币手续费
			BigDecimal handlingFee = baseHandlingFee.multiply(exchangeRate).setScale(8, RoundingMode.DOWN);
			withdrawalOrderEntity.setHandlingFee(handlingFee);
			//渠道到账金额计价金额转渠道法币
			BigDecimal orderAmount = baseOrderAmount.multiply(exchangeRate.setScale(8, RoundingMode.DOWN));
			//汇差收取金额计价单位
			BigDecimal exchangeDifferenceFee = channelConfigEntity.getUserExchangeDifferencePercentage().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN);
			//汇差收取费用USD
			withdrawalOrderEntity.setOrderAmount(orderAmount);
			withdrawalOrderEntity.setExchangeDifferenceFee(exchangeDifferenceFee);
			//实际到账法币金额（基准货币转)
			BigDecimal receiptAmount = getReceiptAmount(exchangeRateEntity, channelConfigEntity, withdrawalOrderAddDTO.getBaseOrderAmount());
			//到账金额USD不需要换汇
			BigDecimal baseReceiptAmount = withdrawalOrderAddDTO.getBaseOrderAmount().subtract(baseHandlingFee);
			withdrawalOrderEntity.setReceiptAmount(receiptAmount);
			withdrawalOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
			//渠道手续费
			withdrawalOrderEntity.setChannelHandlingFee(getChannelHandlingFee(channelConfigEntity, baseReceiptAmount).multiply(channelConfigEntity.getChannelExchangeRate()));
		}
		super.saveOrUpdate(withdrawalOrderEntity);
		//生成提币订单，调资金服务扣减资金
		AccountEntity accountEntity = accountEntityR.getData();
		Assert.isTrue(accountEntity.getMoney().compareTo(withdrawalOrderEntity.getBaseReceiptAmount()) > 0, I18nUtil.language("payment.money.error"));
		PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
		payAccountChangeVO.setType(MoneyRecordsType.WITHDRAWAL);
		payAccountChangeVO.setAccountId(withdrawalOrderAddDTO.getTradeAccountId());
		//合并到账金额和手续费扣钱
		payAccountChangeVO.setMoney(withdrawalOrderEntity.getBaseOrderAmount().negate());
		payAccountChangeVO.setOrderNo(withdrawalOrderEntity.getOrderNo());
		log.info("出金扣钱入参={}", JSON.toJSON(payAccountChangeVO));
		R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
		log.info("出金扣钱结果={}", JSON.toJSON(booleanR));
		if (!booleanR.isSuccess()) {
			throw new IllegalArgumentException(booleanR.getMsg());
		}
		//更新出金余额
		withdrawalOrderEntity.setBalance(booleanR.getData().getMoney());
		super.saveOrUpdate(withdrawalOrderEntity);
		WithdrawalOrderResultVO withdrawalOrderResultVO = new WithdrawalOrderResultVO();
		withdrawalOrderResultVO.setId(withdrawalOrderEntity.getId());
		return withdrawalOrderResultVO;
	}

	/**
	 * 渠道出金手续费
	 *
	 * @param channelConfigEntity
	 * @param baseReceiptAmount
	 * @return
	 */
	private BigDecimal getChannelHandlingFee(ChannelConfigEntity channelConfigEntity, BigDecimal baseReceiptAmount) {
		//计费渠道手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
		BigDecimal channelSingleFixedFee = channelConfigEntity.getChannelSingleFixedFee();
		BigDecimal fee = channelSingleFixedFee.add(channelConfigEntity.getChannelTradePercentageFee().multiply(baseReceiptAmount).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN));
		if (fee.compareTo(channelConfigEntity.getChannelSingleLeastFee()) < 0) {
			return channelConfigEntity.getChannelSingleLeastFee();
		}
		return fee;
	}

	private BigDecimal getBaseHandlingFee(ChannelConfigEntity channelConfigEntity, BigDecimal baseOrderAmount) {
		//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
		BigDecimal userSingleFixedFee = channelConfigEntity.getUserSingleFixedFee();
		BigDecimal fee = userSingleFixedFee.add(channelConfigEntity.getUserTradePercentageFee().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN));
		if (fee.compareTo(channelConfigEntity.getUserSingleLeastFee()) < 0) {
			return channelConfigEntity.getUserSingleLeastFee();
		}
		return fee;
	}

	/**
	 * 手續費：單筆最低手續費 或 入金金額 * 交易百分比手續費 + 單筆固定手續費
	 * 出金平臺匯差： 1 - 匯差
	 * 入金平臺匯差： 1 + 匯差
	 * 出金匯率：平臺匯率 * 出金匯差
	 * 入金匯率：平臺匯率 * 入金匯差
	 * 實出金額： （金額 - 手續費） * 出金匯率
	 * 實入金額：  （金額 + 手續費） * 入金匯率
	 *
	 * @param channelConfigEntity
	 * @param baseOrderAmount
	 * @return
	 */
	private BigDecimal getReceiptAmount(ExchangeRateEntity exchangeRateEntity, ChannelConfigEntity channelConfigEntity, BigDecimal baseOrderAmount) {
		BigDecimal baseHandlingFee = getBaseHandlingFee(channelConfigEntity,baseOrderAmount);
		BigDecimal userExchangeDifference = exchangeRateEntity.getExchangeRatio().multiply(BigDecimal.valueOf(1).subtract(channelConfigEntity.getUserExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
		return (baseOrderAmount.subtract(baseHandlingFee)).multiply(userExchangeDifference);
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.APPROVAL, param = "#withdrawalOrderApprovalVO.id")
	public Boolean approval(WithdrawalOrderApprovalVO withdrawalOrderApprovalVO) {
		log.info("提币审核入参={}", JSON.toJSON(withdrawalOrderApprovalVO));
		//数据校验
		WithdrawalOrderEntity withdrawalOrderEntity = super.getById(withdrawalOrderApprovalVO.getId());
		ChannelConfigEntity channelConfigEntity = channelConfigService.getById(withdrawalOrderEntity.getChannelId());
		withdrawalOrderEntity.setRemark(withdrawalOrderApprovalVO.getRemark());
		withdrawalOrderEntity.setApprover(AuthUtil.getUserAccount());
		if (withdrawalOrderApprovalVO.getApprovalType().getStatus() == ApprovalEnum.PASS.getStatus() && withdrawalOrderEntity.getStatus().getStatus() == 3) {
			throw new IllegalArgumentException(I18nUtil.language("payment.witdrawal.approval.s"));
		} else if (withdrawalOrderApprovalVO.getApprovalType().getStatus() == ApprovalEnum.FAIL.getStatus() && withdrawalOrderEntity.getStatus().getStatus() == 4) {
			throw new IllegalArgumentException(I18nUtil.language("payment.witdrawal.approval.s"));
		}
		if (withdrawalOrderApprovalVO.getApprovalType().getStatus() == ApprovalEnum.PASS.getStatus()) {
			//链类型置为提现中
			withdrawalOrderEntity.setStatus(WOrdrderSatusEnum.WITHDRAW);
			if (withdrawalOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.OTC)) {
				withdrawalOrderEntity.setReceiptTime(new Date());
				withdrawalOrderEntity.setStatus(WOrdrderSatusEnum.RECEIPT);
				//把银行卡放进地址库
				QueryWrapper<WithdrawalBankEntity> bankEntityQueryWrapper = new QueryWrapper<>();
				bankEntityQueryWrapper.eq("bank_card", withdrawalOrderEntity.getAddress());
				bankEntityQueryWrapper.eq("is_deleted", 0);
				WithdrawalBankEntity withdrawalBankEntityUpdate = withdrawalBankService.getOne(bankEntityQueryWrapper);
				WithdrawalBankEntity withdrawalBankEntity = new WithdrawalBankEntity();
				withdrawalBankEntity.setBankCard(withdrawalOrderEntity.getAddress());
				withdrawalBankEntity.setBankName(withdrawalOrderEntity.getBankName());
				withdrawalBankEntity.setUserName(withdrawalOrderEntity.getUserName());
				withdrawalBankEntity.setUserId(withdrawalOrderEntity.getUserId());
				withdrawalBankEntity.setCreateTime(null == withdrawalBankEntityUpdate ? new Date() : null);
				withdrawalBankEntity.setId(null != withdrawalBankEntityUpdate ? withdrawalBankEntityUpdate.getId() : null);
				withdrawalBankService.saveOrUpdate(withdrawalBankEntity);
				sendMessage(withdrawalOrderEntity,withdrawalOrderEntity.getBaseOrderAmount());
			} else if (withdrawalOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.CHAIN)) {
				String currency = channelConfigEntity.getChannelNo();
				try {
					int scale = 2;
					if (currency.equals("USDC-TRC20")) {
						scale = 6;
					}
					String amount = withdrawalOrderEntity.getReceiptAmount().setScale(scale, RoundingMode.DOWN).toString();
					log.info("渠道提币请求入参:url={},pid={},apiKey={},address={},currency={},amount={},thirdPartyId={},callbackUrl={},remark={}", channelConfigEntity.getChannelApiUrl(), channelConfigEntity.getChannelMenchantNo(), channelConfigEntity.getChannelApiKey(), withdrawalOrderEntity.getAddress(), amount, currency, withdrawalOrderEntity.getOrderNo(), callBackUrl + "?apiKey=" + channelConfigEntity.getChannelApiKey(), channelConfigEntity.getChannelNo());
					Result<Payout> result = cregisClient.payout(channelConfigEntity.getChannelApiUrl(), channelConfigEntity.getChannelMenchantNo(), channelConfigEntity.getChannelApiKey(), withdrawalOrderEntity.getAddress(), currency, amount, withdrawalOrderEntity.getOrderNo(), callBackUrl + "?apiKey=" + channelConfigEntity.getChannelApiKey(), channelConfigEntity.getChannelNo());
					log.info("渠道提币请求结果={}", JSON.toJSON(result));
					if (!result.isOk()) {
						throw new IllegalArgumentException("请求三方支付接口失败" + result.getMsg());
					}
					Payout payout = result.getData();
					withdrawalOrderEntity.setChannelOrderNo(payout.getCid().toString());
				} catch (Exception e) {
					log.error("审核提币失败={}，原因", e.getMessage());
					throw new IllegalArgumentException("支付异常" + e.getMessage());
				}
			}
			super.updateById(withdrawalOrderEntity);
		} else if (withdrawalOrderApprovalVO.getApprovalType().getStatus() == ApprovalEnum.FAIL.getStatus()) {
			withdrawalOrderEntity.setStatus(WOrdrderSatusEnum.FAIL);
			super.updateById(withdrawalOrderEntity);
			//退回手续费和充值费用
			PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
			payAccountChangeVO.setType(MoneyRecordsType.BACK);
			payAccountChangeVO.setAccountId(withdrawalOrderEntity.getTradeAccountId());
			//合并到账金额和手续费退钱
			payAccountChangeVO.setMoney(withdrawalOrderEntity.getBaseOrderAmount());
			payAccountChangeVO.setRemark(withdrawalOrderEntity.getRemark());
			payAccountChangeVO.setOrderNo(withdrawalOrderEntity.getOrderNo());
			log.info("提币退回资金入参={}", JSON.toJSON(payAccountChangeVO));
			R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
			log.info("提币退回资金结果={}", JSON.toJSON(booleanR));
			Assert.isTrue(booleanR.getData() != null, I18nUtil.language("payment.service.error"));
			sendMessage(withdrawalOrderEntity,withdrawalOrderEntity.getBaseOrderAmount());
		}
		log.info("提币审核成功={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	@Override
	public IPage<WithdrawalOrderPageVO> withdrawalOrderPageList(IPage<WithdrawalOrderPageVO> page, WithdrawalSearchDTO withdrawalSearchDTO) {
		WithdrawalOrderSearchDTO withdrawalOrderSearchDTO = new WithdrawalOrderSearchDTO();
		BeanUtils.copyProperties(withdrawalSearchDTO, withdrawalOrderSearchDTO);
		List<WithdrawalOrderCommonVO> withdrawalOrderEntities = baseMapper.selectWithdrawalOrderPage(page, withdrawalOrderSearchDTO);
		List<WithdrawalOrderPageVO> withdrawalOrderPageVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(withdrawalOrderEntities)) {
			withdrawalOrderEntities.forEach(withdrawalOrderCommonVO -> {
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce = null != withdrawalOrderCommonVO.getExchangeDifferencePercentage() ?
					withdrawalOrderCommonVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
				WithdrawalOrderPageVO withdrawalOrderPageVO = new WithdrawalOrderPageVO();
				BeanUtils.copyProperties(withdrawalOrderCommonVO, withdrawalOrderPageVO);
				withdrawalOrderPageVO.setHandlingFee(withdrawalOrderCommonVO.getBaseHandlingFee());
				withdrawalOrderPageVO.setOrderAmount(withdrawalOrderCommonVO.getBaseOrderAmount());
				BigDecimal userExchangeDifference = withdrawalOrderCommonVO.getExchangeRate().multiply((BigDecimal.valueOf(1).subtract(exchangeDiffercnce)));
				withdrawalOrderPageVO.setExchangeRate(userExchangeDifference);
				withdrawalOrderPageVOList.add(withdrawalOrderPageVO);
			});
		}
		return page.setRecords(withdrawalOrderPageVOList);
	}

	@Override
	public IPage<WithdrawalOrderClientPageVO> withdrawalOrderClientPageList(IPage<WithdrawalOrderClientPageVO> page, WithdrawalClientSearchVO withdrawalSearchVO) {
		log.info("出金记录入参={}",JSON.toJSON(withdrawalSearchVO));
		WithdrawalOrderSearchDTO withdrawalOrderSearchDTO = new WithdrawalOrderSearchDTO();
		BeanUtils.copyProperties(withdrawalSearchVO, withdrawalOrderSearchDTO);
		List<WithdrawalOrderCommonVO> withdrawalOrderEntities = baseMapper.selectClientWithdrawalOrderPage(page, withdrawalOrderSearchDTO);
		List<WithdrawalOrderClientPageVO> withdrawalOrderPageVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(withdrawalOrderEntities)) {
			withdrawalOrderEntities.forEach(withdrawalOrderCommonVO -> {
				WithdrawalOrderClientPageVO withdrawalOrderPageVO = new WithdrawalOrderClientPageVO();
				BeanUtils.copyProperties(withdrawalOrderCommonVO, withdrawalOrderPageVO);
				withdrawalOrderPageVO.setOrderAmount(withdrawalOrderCommonVO.getBaseOrderAmount());
				withdrawalOrderPageVOList.add(withdrawalOrderPageVO);
			});
		}
		log.info("出金记录返回结果={}",JSON.toJSON(withdrawalOrderPageVOList));
		return page.setRecords(withdrawalOrderPageVOList);
	}

	@Override
	public IPage<WithdrawalOrderApprovalPageVO> withdrawalOrderApprovalPageList(IPage<WithdrawalOrderApprovalPageVO> page, WithdrawalOrderApprovalSearchDTO withdrawalOrderApprovalSearchDTO) {
		WithdrawalOrderSearchDTO withdrawalOrderSearchDTO = new WithdrawalOrderSearchDTO();
		BeanUtils.copyProperties(withdrawalOrderApprovalSearchDTO, withdrawalOrderSearchDTO);
		List<WithdrawalOrderCommonVO> withdrawalOrderEntities = baseMapper.selectWithdrawalOrderPage(page, withdrawalOrderSearchDTO);
		List<WithdrawalOrderApprovalPageVO> withdrawalOrderApprovalVOList = new ArrayList<>();
		if (!CollectionUtils.isEmpty(withdrawalOrderEntities)) {
			withdrawalOrderEntities.forEach(withdrawalOrderCommonVO -> {
				WithdrawalOrderApprovalPageVO withdrawalOrderApprovalVO = new WithdrawalOrderApprovalPageVO();
				BeanUtils.copyProperties(withdrawalOrderCommonVO, withdrawalOrderApprovalVO);
				withdrawalOrderApprovalVO.setBankCard(withdrawalOrderCommonVO.getAddress());
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce = null != withdrawalOrderCommonVO.getExchangeDifferencePercentage() ? withdrawalOrderCommonVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
				BigDecimal userExchangeDifference = withdrawalOrderCommonVO.getExchangeRate().multiply((BigDecimal.valueOf(1).subtract(exchangeDiffercnce)));
				withdrawalOrderApprovalVO.setExchangeRate(userExchangeDifference);
				withdrawalOrderApprovalVOList.add(withdrawalOrderApprovalVO);
			});
		}
		return page.setRecords(withdrawalOrderApprovalVOList);
	}

	@Override
	public void withdrawalOrderHandler(CallbackWithdrawalLogDTO callbackWithdrawalLogDTO) {
		QueryWrapper<WithdrawalOrderEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("order_no", callbackWithdrawalLogDTO.getThird_party_id());
		queryWrapper.eq("is_deleted", 0);
		WithdrawalOrderEntity withdrawalOrderEntity = this.getBaseMapper().selectOne(queryWrapper);
		//处理过的数据不重复处理
		if (withdrawalOrderEntity.getStatus().getStatus().intValue() != WOrdrderSatusEnum.WITHDRAW.getStatus().intValue()) {
			return;
		}
		//提币不成功退钱
		if (callbackWithdrawalLogDTO.getStatus().intValue() != WCallBackEnum.SUCCESS.getStatus().intValue()) {
			//退回手续费和充值费用
			PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
			payAccountChangeVO.setType(MoneyRecordsType.BACK);
			payAccountChangeVO.setAccountId(withdrawalOrderEntity.getTradeAccountId());
			payAccountChangeVO.setMoney(withdrawalOrderEntity.getBaseOrderAmount().negate());
			payAccountChangeVO.setRemark(withdrawalOrderEntity.getRemark());
			payAccountChangeVO.setOrderNo(withdrawalOrderEntity.getOrderNo());
			R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
			Assert.isTrue(booleanR.getData() != null, I18nUtil.language("payment.service.error"));
			sendMessage(withdrawalOrderEntity,withdrawalOrderEntity.getBaseReceiptAmount());
		}
		WOrdrderSatusEnum status = convertStatus(callbackWithdrawalLogDTO.getStatus());
		withdrawalOrderEntity.setStatus(status);
		if (callbackWithdrawalLogDTO.getStatus().intValue() == WCallBackEnum.SUCCESS.getStatus().intValue()) {
			withdrawalOrderEntity.setReceiptTime(new Date());
			sendMessage(withdrawalOrderEntity,withdrawalOrderEntity.getBaseReceiptAmount());
		}
		super.updateById(withdrawalOrderEntity);
	}

	@Async
	private void sendMessage(WithdrawalOrderEntity withdrawalOrderEntity,BigDecimal money){
		String language = (String) redisTemplate.opsForValue().get(CacheKeys.USER_LANGUAGE_KEY + withdrawalOrderEntity.getUserId());
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("userUid", withdrawalOrderEntity.getAccount());
		jsonParam.put("money",withdrawalOrderEntity.getBaseOrderAmount());
		jsonParam.put("status",withdrawalOrderEntity.getStatus().equals(WOrdrderSatusEnum.RECEIPT)?I18nUtil.languageStr("crm.audit.kyc.status.suc",language):I18nUtil.language("crm.audit.kyc.status.fail",language));
		TemplateMessageVO templateMessage = new TemplateMessageVO(withdrawalOrderEntity.getUserId(), MessagePushEnum.WITHDRAWAL.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateMessage));
		User user=userClient.userInfoById(withdrawalOrderEntity.getUserId()).getData();
		if(!StringUtils.isEmpty(user.getEmail())){
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.WITHDRAWAL.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
				log.info("出金发邮箱成功={}",user.getEmail());
			}
		}

	}

	@Override
	public Page<WithdrawalOrderCPageVO> withdrawalCrmOrderPageList(WithdrawalOrderReqDTO withdrawalOrderReqDTO) {
		Query query = new Query();
		BeanUtils.copyProperties(withdrawalOrderReqDTO, query);
		IPage<WithdrawalOrderCPageVO> page = Condition.getPage(query);
		List<WithdrawalOrderCPageVO> withdrawalOrderPageVOList = baseMapper.selectWithdrawalOrderCPage(page, withdrawalOrderReqDTO);
		if (!CollectionUtils.isEmpty(withdrawalOrderPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = withdrawalOrderPageVOList.stream().map(WithdrawalOrderCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			withdrawalOrderPageVOList.forEach(withdrawalOrderCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(withdrawalOrderCPageVO.getUserId());
				withdrawalOrderCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(withdrawalOrderCPageVO.getUserId());
				if (null != kycAuthEntity) {
					withdrawalOrderCPageVO.setLastName(kycAuthEntity.getLastName());
					withdrawalOrderCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
			});
		}
		return (Page<WithdrawalOrderCPageVO>) page.setRecords(withdrawalOrderPageVOList);
	}

	@Override
	public Page<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailPageList(WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO) {
		Query query = new Query();
		IPage<WithdrawalOrderDetailCPageVO> page = Condition.getPage(query);
		List<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailCPageVOS = baseMapper.selectWithdrawalOrderDetailPage(page, withdrawalOrderDetailReqDTO);
		if (!CollectionUtils.isEmpty(withdrawalOrderDetailCPageVOS)) {
			//拼装渠道信息
			List<Long> userIdList = withdrawalOrderDetailCPageVOS.stream().map(WithdrawalOrderDetailCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			Map<Long, Object> userInfMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			mappingUserInfo(userDetailVOR.getData(), userInfMap);
			withdrawalOrderDetailCPageVOS.forEach(withdrawalOrderDetailCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(withdrawalOrderDetailCPageVO.getUserId());
				withdrawalOrderDetailCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(withdrawalOrderDetailCPageVO.getUserId());
				if (null != kycAuthEntity) {
					withdrawalOrderDetailCPageVO.setLastName(kycAuthEntity.getLastName());
					withdrawalOrderDetailCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
				//获取用户基础信息
				User user = (User) userInfMap.get(withdrawalOrderDetailCPageVO.getUserId());
				if (null != user) {
					withdrawalOrderDetailCPageVO.setPhone(user.getPhone());
					withdrawalOrderDetailCPageVO.setEmail(user.getEmail());
					withdrawalOrderDetailCPageVO.setRegTime(user.getCreateTime());
				}
			});
		}
		return (Page<WithdrawalOrderDetailCPageVO>) page.setRecords(withdrawalOrderDetailCPageVOS);
	}

	@Override
	public List<DwReportVO> getDwReportData(DwReportReqDTO dwReportReqDTO) {
		List<DwReportVO> dwReportVOList = depositOrderService.getDwReportData(dwReportReqDTO);
		return dwReportVOList;
	}

	@Override
	public WOrderDetailVO getOrderDetail(Long id) {
		WithdrawalOrderEntity withdrawalOrderEntity = super.getById(id);
		WOrderDetailVO wOrderDetailVO = new WOrderDetailVO();
		BeanUtils.copyProperties(withdrawalOrderEntity, wOrderDetailVO);
		return wOrderDetailVO;
	}

	private void mappingUserInfo(UserDetailVO data, Map<Long, Object> userInfMap) {
		if (null != data && !CollectionUtils.isEmpty(data.getUserList())) {
			data.getUserList().forEach(user -> {
				userInfMap.put(user.getId(), user);
			});
		}
	}

	private void mappingUserKycInfo(UserDetailVO data, Map<Long, Object> userKycInfoMap) {
		if (null != data && !CollectionUtils.isEmpty(data.getKycAuthEntityList())) {
			data.getKycAuthEntityList().forEach(kycAuthEntity -> {
				userKycInfoMap.put(kycAuthEntity.getClientId(), kycAuthEntity);
			});
		}
	}

	private void mappingOperationChannelUser(List<OperationChannelRelayionVO> operationChannelRelayionVOS, Map<Long, Long> resultMap) {
		if (!CollectionUtils.isEmpty(operationChannelRelayionVOS)) {
			operationChannelRelayionVOS.forEach(operationChannelRelayionVO -> {
				resultMap.put(operationChannelRelayionVO.getClientId(), operationChannelRelayionVO.getChannelId());
			});
		}
	}

	private WOrdrderSatusEnum convertStatus(Integer status) {
		//status 2签名驳回 4审批驳回 6交易成功 7交易失败
		if (status.intValue() == 6) {
			return WOrdrderSatusEnum.RECEIPT;
		} else if (status.intValue() == 2) {
			return WOrdrderSatusEnum.FAIL;
		} else {
			return WOrdrderSatusEnum.FAIL;
		}
	}


}
