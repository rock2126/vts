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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cregis.core.client.CregisClient;
import com.cregis.core.model.AddressInner;
import com.cregis.core.model.ProjectAddress;
import com.cregis.core.model.Result;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.CacheKeys;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.enums.WsMsg;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.common.vo.WsMsgVO;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IDictClient;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.IAccountGroupClient;
import org.trade.core.vo.PayAccountChangeVO;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.feign.IClient;
import org.trade.crm.vo.UserDetailVO;
import org.trade.operation.feign.IOperationChannelClient;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.OperationChannelRelayionVO;
import org.trade.payment.common.IWsMsgTypeService;
import org.trade.payment.common.PaymentValidation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.trade.payment.constant.KeyConstant;
import org.trade.payment.constant.PaymentLockConstant;
import org.trade.payment.dto.*;
import org.trade.payment.entity.*;
import org.trade.payment.enums.*;
import org.trade.payment.excel.DepositOrderExcel;
import org.trade.payment.mapper.DepositOrderMapper;
import org.trade.payment.service.*;
import org.trade.payment.util.NumbersUtils;
import org.trade.payment.util.QRCodeGenerator;
import org.trade.payment.vo.*;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * 入金订单表 服务实现类
 *
 * @author sam
 * @since 2024-12-11
 */
@Service
@RefreshScope
@Slf4j
public class DepositOrderServiceImpl extends ServiceImpl<DepositOrderMapper, DepositOrderEntity> implements IDepositOrderService {

	@Value("${callback.recharge.uri}")
	private String callBackUrl;

	@Value("${cancel.order.time:5}")
	private Integer time;

	@Value("${cancel.order.size}")
	private Integer canlOrderSize;


	@Autowired
	private CregisClient cregisClient;

	@Autowired
	private AddressAllocationService addressAllocationService;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private IDictClient dictClient;

	@Resource
	private IRechargeAddressService rechargeAddressService;

	@Resource
	private IChannelConfigService channelConfigService;

	@Autowired
	private IAccountClient accountClient;

	@Resource
	private IExchangeRateService exchangeRateService;

	@Resource
	private IAccountGroupClient accountGroupClient;

	@Resource
	private IOperationChannelClient operationChannelClient;

	@Resource
	private IClient clientService;

	@Resource
	@Lazy
	private IReceiveResourceService receiveResourceService;

	@Resource
	private RedisTemplate redisTemplate;

	@Resource
	private IWsMsgTypeService wsMsgTypeService;

	@Value("${sms.open}")
	private Boolean smsOpen;

	@Autowired
	private RabbitTemplate rabbitTemplate;


	@Override
	public IPage<DepositOrderClientPageVO> selectDepositOrderPage(IPage<DepositOrderClientPageVO> page, DepositOrderClientQueryDTO depositOrderQueryVO) {
		DepositOrderQueryDTO orderQueryVO = new DepositOrderQueryDTO();
		BeanUtils.copyProperties(depositOrderQueryVO, orderQueryVO);
		orderQueryVO.setUserId(AuthUtil.getUserId());
		List<DepositOrderPageVO> depositOrderCPageVOList = baseMapper.selectClientDepositOrderPage(page, orderQueryVO);
		List<DepositOrderClientPageVO> depositOrderClientPageVOS = new ArrayList<>();
		if (!CollectionUtils.isEmpty(depositOrderCPageVOList)) {
			depositOrderCPageVOList.forEach(depositOrderPageVO -> {
				DepositOrderClientPageVO depositOrderClientPageVO = new DepositOrderClientPageVO();
				BeanUtils.copyProperties(depositOrderPageVO, depositOrderClientPageVO);
				//订单金额转义成到账金额
				depositOrderClientPageVO.setBaseOrderAmount(depositOrderPageVO.getRequestedBaseAmount() != null
                    ? depositOrderPageVO.getRequestedBaseAmount() : depositOrderPageVO.getBaseReceiptAmount());
				depositOrderClientPageVOS.add(depositOrderClientPageVO);
			});
		}
		page.setRecords(depositOrderClientPageVOS);
		return page;
	}

	@Override
	public IPage<DepositOrderPageVO> depositOrderListPage(IPage<DepositOrderPageVO> page, DepositOrderQueryDTO depositOrderQueryDTO) {
		List<DepositOrderPageVO> depositOrderCPageVOList = baseMapper.selectDepositOrderPage(page, depositOrderQueryDTO);
		if (!CollectionUtils.isEmpty(depositOrderCPageVOList)) {
			depositOrderCPageVOList.forEach(depositOrderPageVO -> {
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce = null != depositOrderPageVO.getExchangeDifferencePercentage() ? depositOrderPageVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
				BigDecimal userExchangeDifference = depositOrderPageVO.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
				depositOrderPageVO.setExchangeRate(userExchangeDifference);
				depositOrderPageVO.setReceiptAmount(null != depositOrderPageVO.getReceiptAmount() ? depositOrderPageVO.getReceiptAmount().setScale(2, RoundingMode.DOWN) : BigDecimal.ZERO);
				//用客户到账金额转义订单金额
				depositOrderPageVO.setBaseOrderAmount(depositOrderPageVO.getBaseReceiptAmount());
			});
		}
		return page.setRecords(depositOrderCPageVOList);
	}

	@Override
	public List<DepositOrderExcel> exportDepositOrder(Wrapper<DepositOrderEntity> queryWrapper) {
		List<DepositOrderExcel> DepositOrderList = baseMapper.exportDepositOrder(queryWrapper);
		return DepositOrderList;
	}


	public void sendDelayedMessage(String message, long delay) {
		rabbitTemplate.convertAndSend(RabbitMqConstant.MAIN_EXCHANGE, RabbitMqConstant.ROUTING_KEY, message, msg -> {
			msg.getMessageProperties().setExpiration(String.valueOf(delay)); // 设置消息的TTL
			return msg;
		});
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.CREATE_D_ORDER, param = "#depositOrderAddDTO.channelId")
	public DepositOrderResultVO createDepositOrder(DepositOrderAddDTO depositOrderAddDTO) {
		log.info("支付订单入金参数={}", JSON.toJSON(depositOrderAddDTO));
		DepositOrderResultVO depositOrderResultVO = new DepositOrderResultVO();
		//校验是否是自己的交易账户ID
		R<AccountEntity> accountEntityR = accountClient.getAccount(depositOrderAddDTO.getTradeAccountId());
		if (accountEntityR == null || !accountEntityR.isSuccess() || accountEntityR.getData() == null
			|| !Objects.equals(accountEntityR.getData().getClientId(), AuthUtil.getUserId())) {
			throw new IllegalArgumentException("帳號異常,請重新登入");
		}
		//查询渠道配置信息
		ChannelConfigEntity channelConfigEntity = channelConfigService.getById(depositOrderAddDTO.getChannelId());
		PaymentValidation.channel(channelConfigEntity);
		if (channelConfigEntity.getPaymentType() == ChanelPaymentTypeEnum.CHAIN) {
			PaymentValidation.cregis(channelConfigEntity);
		}
		Date currentTime = new Date();
		//订单汇率
		ExchangeRateEntity exchangeRateEntity = exchangeRateService.getById(channelConfigEntity.getExchangeRateId());
		PaymentValidation.rate(exchangeRateEntity);
		R<String> stringR = accountGroupClient.getAccountGroup(accountEntityR.getData().getAccountGroupId());
		AccountGroupEntity accountGroupEntity = JSON.parseObject(stringR.getData(), AccountGroupEntity.class);
		//同一渠道同一用户组创建的订单，订单失效后，可以再次调用，直接返回已存在的信息
		DepositOrderEntity depositOrderEntity = saveDepositOrder(channelConfigEntity, depositOrderAddDTO, accountGroupEntity, exchangeRateEntity);
		depositOrderResultVO.setCanncelOrderTime(time);
		if (channelConfigEntity.getPaymentType().equals(ChanelPaymentTypeEnum.OTC)) {
			//出入金大小限制校验
			boolean isInRange = channelConfigEntity.getSingleAmountMax().compareTo(depositOrderAddDTO.getBaseOrderAmount()) >= 0 && channelConfigEntity.getSingleAmountMin().compareTo(depositOrderAddDTO.getBaseOrderAmount()) <= 0;
			Assert.isTrue(isInRange, I18nUtil.language("payment.d.limit"));
			//存在同一个支付方式和账户组的订单则返回已创建好的
			Boolean result = checkDepositOrderIsNotNull(depositOrderResultVO, depositOrderAddDTO);
			if (result) {
				return depositOrderResultVO;
			}
			String countKey = KeyConstant.ORDER_KEY_PREFIX + KeyConstant.CANCEL_COUNT + channelConfigEntity.getChannelNoValue() + AuthUtil.getUserId();
			//当天取消三次不能再选择该渠道
			if (redisTemplate.hasKey(countKey)) {
				long count = Long.parseLong(String.valueOf(redisTemplate.opsForValue().get(countKey)));
				Assert.isTrue(count < canlOrderSize, I18nUtil.language("payment.cancel.limit"));
			}
			depositOrderEntity.setCreateTime(currentTime);
			depositOrderResultVO.setCreateTime(currentTime);
			//汇差收取
			BigDecimal userDifferenceFee = channelConfigEntity.getUserExchangeDifferencePercentage().multiply(depositOrderAddDTO.getBaseOrderAmount());
			BigDecimal baseHandlingFee = getBaseHandlingFee(channelConfigEntity, depositOrderAddDTO.getBaseOrderAmount());
			depositOrderEntity.setBaseHandlingFee(baseHandlingFee);
			//换汇含汇差
			BigDecimal exchangeRate = exchangeRateEntity.getExchangeRatio().multiply(BigDecimal.valueOf(1).add(null != channelConfigEntity.getUserExchangeDifferencePercentage() ? channelConfigEntity.getUserExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
			depositOrderEntity.setHandlingFee(baseHandlingFee.multiply(exchangeRate));
			//客户支付法币
			BigDecimal receiptAmount = getReceiptAmount(exchangeRateEntity, channelConfigEntity, depositOrderAddDTO);
			//实际支付金额USD
			//BigDecimal baseReceiptAmount = receiptAmount.divide(exchangeRate, 8, RoundingMode.DOWN);
			depositOrderEntity.setOrderAmount(depositOrderAddDTO.getBaseOrderAmount().multiply(exchangeRate));
			//订单到账金额
			depositOrderEntity.setBaseReceiptAmount(depositOrderAddDTO.getBaseOrderAmount());
			//客户支付法币
			depositOrderEntity.setReceiptAmount(receiptAmount);
			depositOrderEntity.setExchangeDifferencePercentage(channelConfigEntity.getUserExchangeDifferencePercentage());
			depositOrderEntity.setExchangeDifferenceFee(userDifferenceFee);
			//平台手续费（渠道收）
			depositOrderEntity.setChannelHandlingFee(getChannelHandlingFee(channelConfigEntity, depositOrderAddDTO.getBaseOrderAmount().add(baseHandlingFee)));
			depositOrderEntity.setChannelExchangeRate(channelConfigEntity.getChannelExchangeRate());
			//收款资源查找
			ReceiveResource receiveResource = getReceiveResource(channelConfigEntity, depositOrderEntity);
			//支付金额=充值金额-手续费-汇差
			depositOrderEntity.setQrCode(receiveResource.getPaymentCode());
			//银行卡信息
			depositOrderEntity.setAddress(receiveResource.getAccount());
			depositOrderEntity.setBankName(receiveResource.getBankName());
			depositOrderEntity.setUserName(receiveResource.getName());
			//订单转入金额
			depositOrderEntity.setBaseOrderAmount(depositOrderAddDTO.getBaseOrderAmount().add(depositOrderEntity.getBaseHandlingFee()));
			super.saveOrUpdate(depositOrderEntity);
			depositOrderResultVO.setId(depositOrderEntity.getId());
			depositOrderResultVO.setReceiptAmount(depositOrderEntity.getReceiptAmount());
			depositOrderResultVO.setUserName(receiveResource.getName());
			depositOrderResultVO.setBankCard(receiveResource.getAccount());
			depositOrderResultVO.setBankName(receiveResource.getBankName());
			depositOrderResultVO.setQrCode(receiveResource.getPaymentCode());
			depositOrderResultVO.setSymbol(receiveResource.getSymbol());
			currentTime = new Date();
			depositOrderResultVO.setCreateTime(currentTime);
			log.info("支付订单入金结果={}", JSON.toJSON(depositOrderResultVO));
		} else if (channelConfigEntity.getPaymentType().equals(ChanelPaymentTypeEnum.CHAIN)) {
			RechargeAddressEntity rechargeAddressEntity = null;

			try {
				DepositOrderEntity depositOrderEntityQry = this.getDepositOrderByParam(depositOrderAddDTO);
				if (null != depositOrderEntityQry) {
					depositOrderResultVO.setCreateTime(depositOrderEntityQry.getCreateTime());
					depositOrderResultVO.setAddress(depositOrderEntityQry.getAddress());
					depositOrderResultVO.setId(depositOrderEntityQry.getId());
					depositOrderResultVO.setQrCode(QRCodeGenerator.generateQRCodeImage(depositOrderEntityQry.getAddress()));
                    copyChainQuote(depositOrderEntityQry, depositOrderResultVO);
					//校验地址是否为本链的钱包地址，防止被串改
					Result<AddressInner> addressInnerResult = cregisClient.addressInner(channelConfigEntity.getChannelApiUrl(), channelConfigEntity.getChannelMenchantNo(), channelConfigEntity.getChannelApiKey(), channelConfigEntity.getChannelNoValue(), depositOrderEntityQry.getAddress());
					Assert.isTrue(addressInnerResult.isOk(), I18nUtil.language("validate.not_null"));
					return depositOrderResultVO;
				}
                var quote = org.trade.payment.common.DepositQuote.calculate(depositOrderAddDTO.getBaseOrderAmount(),
                    channelConfigEntity, exchangeRateEntity.getExchangeRatio());
                depositOrderEntity.setRequestedBaseAmount(quote.requested());
                depositOrderEntity.setExpectedPayAmount(quote.payable());
                depositOrderEntity.setBaseHandlingFee(quote.fee());
                depositOrderEntity.setHandlingFee(quote.fee().multiply(quote.rate()));
                depositOrderEntity.setBaseOrderAmount(quote.requested().add(quote.fee()));
                rechargeAddressEntity = addressAllocationService.allocate(channelConfigEntity,
                    AuthUtil.getUserId(), depositOrderAddDTO.getTradeAccountId(), callBackUrl);
                final Long allocatedId = rechargeAddressEntity.getId();
                org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                    new org.springframework.transaction.support.TransactionSynchronization() {
                        @Override public void afterCompletion(int status) {
                            if (status != STATUS_COMMITTED) addressAllocationService.release(allocatedId);
                        }
                    });
				depositOrderEntity.setOrderAmount(quote.payable());
				//汇差收取百分比存储
				depositOrderEntity.setCreateTime(currentTime);
				depositOrderEntity.setAddress(rechargeAddressEntity.getAddress());
				String qrCode = QRCodeGenerator.generateQRCodeImage(rechargeAddressEntity.getAddress());
				depositOrderEntity.setQrCode(qrCode);
				depositOrderEntity.setReleaseStatus(1);

				super.saveOrUpdate(depositOrderEntity);
				currentTime = new Date();
				depositOrderResultVO.setCreateTime(currentTime);
				depositOrderResultVO.setAddress(depositOrderEntity.getAddress());
				depositOrderResultVO.setId(depositOrderEntity.getId());
				depositOrderResultVO.setQrCode(qrCode);
                copyChainQuote(depositOrderEntity, depositOrderResultVO);
			} catch (Exception e) {
				//如果有异常，调链上的钱包地址确保先保存
				if (rechargeAddressEntity != null && rechargeAddressEntity.getId() != null) {
					addressAllocationService.release(rechargeAddressEntity.getId());
				}
				throw new IllegalArgumentException(e.getMessage());
			}
		}
		sendDelayedMessage(depositOrderEntity.getOrderNo(), depositOrderResultVO.getCanncelOrderTime() * 60 * 1000 - 3000);
		return depositOrderResultVO;
	}



    private void copyChainQuote(DepositOrderEntity order, DepositOrderResultVO result) {
        result.setOrderNo(order.getOrderNo());
        result.setRequestedBaseAmount(order.getRequestedBaseAmount());
        result.setExpectedPayAmount(order.getExpectedPayAmount());
        result.setBaseHandlingFee(order.getBaseHandlingFee());
        result.setExchangeRate(order.getExchangeRate().multiply(BigDecimal.ONE.add(
            (order.getExchangeDifferencePercentage() == null ? BigDecimal.ZERO : order.getExchangeDifferencePercentage())
                .divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN))));
        result.setSymbol(order.getSymbol());
    }

	private Boolean checkDepositOrderIsNotNull(DepositOrderResultVO depositOrderResultVO, DepositOrderAddDTO depositOrderAddDTO) {
		DepositOrderEntity depositOrderEntityQry = this.getOtcDepositOrderByParam(depositOrderAddDTO);
		if (null != depositOrderEntityQry) {
			//支付金额=充值金额-手续费-汇差
			depositOrderResultVO.setReceiptAmount(depositOrderEntityQry.getReceiptAmount());
			depositOrderResultVO.setUserName(depositOrderEntityQry.getUserName());
			depositOrderResultVO.setBankCard(depositOrderEntityQry.getAddress());
			depositOrderResultVO.setBankName(depositOrderEntityQry.getBankName());
			depositOrderResultVO.setQrCode(depositOrderEntityQry.getQrCode());
			depositOrderResultVO.setSymbol(depositOrderEntityQry.getSymbol());
			depositOrderResultVO.setId(depositOrderEntityQry.getId());
			depositOrderResultVO.setCreateTime(depositOrderEntityQry.getCreateTime());
			return Boolean.TRUE;
		}
		return Boolean.FALSE;
	}

	private DepositOrderEntity saveDepositOrder(ChannelConfigEntity channelConfigEntity, DepositOrderAddDTO depositOrderAddDTO, AccountGroupEntity accountGroupEntity, ExchangeRateEntity exchangeRateEntity) {
		DepositOrderEntity depositOrderEntity = new DepositOrderEntity();
		BeanUtils.copyProperties(depositOrderAddDTO, depositOrderEntity);
		String orderNo = NumbersUtils.createUUIDNo(NumberType.D);
		depositOrderEntity.setPaymentType(channelConfigEntity.getPaymentType());
		depositOrderEntity.setOrderNo(orderNo);
		//钱包地址占用
		depositOrderEntity.setReleaseStatus(1);
		depositOrderEntity.setChannelNoValue(channelConfigEntity.getChannelNoValue());
		depositOrderEntity.setUserId(AuthUtil.getUserId());
		depositOrderEntity.setAccount(AuthUtil.getUserAccount());
		depositOrderEntity.setTradeAccountId(depositOrderAddDTO.getTradeAccountId());
		depositOrderEntity.setSymbol(channelConfigEntity.getSymbol());
		depositOrderEntity.setGroupCode(accountGroupEntity.getGroupCode());
		depositOrderEntity.setGroupName(accountGroupEntity.getGroupName());
		depositOrderEntity.setBaseCurrency(channelConfigEntity.getBaseCurrency());
		depositOrderEntity.setChannelExchangeRate(channelConfigEntity.getChannelExchangeRate());
		depositOrderEntity.setChannelSettlementCurrency(channelConfigEntity.getChannelSettlementCurrency());
		//汇差收取百分比存储
		depositOrderEntity.setExchangeDifferencePercentage(channelConfigEntity.getUserExchangeDifferencePercentage());
		depositOrderEntity.setExchangeRate(exchangeRateEntity.getExchangeRatio());
		depositOrderEntity.setChannelName(channelConfigEntity.getChannelName());
		depositOrderEntity.setChannelType(channelConfigEntity.getChannelType());
		depositOrderEntity.setChannelNo(channelConfigEntity.getChannelNo());
		depositOrderEntity.setUserSingleFixedFee(channelConfigEntity.getUserSingleFixedFee());
		depositOrderEntity.setUserSingleLeastFee(channelConfigEntity.getUserSingleLeastFee());
		depositOrderEntity.setUserTradePercentageFee(channelConfigEntity.getUserTradePercentageFee());

		depositOrderEntity.setChannelSingleFixedFee(channelConfigEntity.getChannelSingleFixedFee());
		depositOrderEntity.setChannelSingleLeastFee(channelConfigEntity.getChannelSingleLeastFee());
		depositOrderEntity.setChannelTradePercentageFee(channelConfigEntity.getChannelTradePercentageFee());
		depositOrderEntity.setChannelRevealName(channelConfigEntity.getChannelRevealName());
		return depositOrderEntity;
	}


	private BigDecimal getBaseHandlingFee(ChannelConfigEntity channelConfigEntity, BigDecimal baseOrderAmount) {
		//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
		BigDecimal userSingleFixedFee = channelConfigEntity.getUserSingleFixedFee();
		BigDecimal fee = userSingleFixedFee.add(channelConfigEntity.getUserTradePercentageFee().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN));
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
	 * @param depositOrderAddDTO
	 * @return
	 */
	private BigDecimal getReceiptAmount(ExchangeRateEntity exchangeRateEntity, ChannelConfigEntity channelConfigEntity, DepositOrderAddDTO depositOrderAddDTO) {
		BigDecimal baseHandlingFee = getBaseHandlingFee(channelConfigEntity, depositOrderAddDTO);
		BigDecimal userExchangeDifference = exchangeRateEntity.getExchangeRatio().multiply(BigDecimal.valueOf(1).add(channelConfigEntity.getUserExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
		return depositOrderAddDTO.getBaseOrderAmount().add(baseHandlingFee).multiply(userExchangeDifference);
	}


	private BigDecimal getBaseHandlingFee(ChannelConfigEntity channelConfigEntity, DepositOrderAddDTO depositOrderAddDTO) {
		//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
		BigDecimal userSingleFixedFee = channelConfigEntity.getUserSingleFixedFee();
		BigDecimal fee = userSingleFixedFee.add(channelConfigEntity.getUserTradePercentageFee().multiply(depositOrderAddDTO.getBaseOrderAmount()).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN));
		if (fee.compareTo(channelConfigEntity.getUserSingleLeastFee()) < 0) {
			return channelConfigEntity.getUserSingleLeastFee();
		}
		return fee;
	}


	/**
	 * 获取收款资源
	 *
	 * @param channelConfigEntity
	 * @param depositOrderEntity
	 * @return
	 */
	@RedisLock(value = PaymentLockConstant.USER_PAYMENT_CODE, param = "#channelConfigEntity.id")
	private ReceiveResource getReceiveResource(ChannelConfigEntity channelConfigEntity, DepositOrderEntity depositOrderEntity) {
		List<ReceiveResource> receiveResources = receiveResourceService.getByChannelId(channelConfigEntity.getId(), null);
		Assert.isTrue(!CollectionUtils.isEmpty(receiveResources), I18nUtil.language("payment.channel_error"));
		Set<Long> checkedIds = new HashSet<>(); // 存储已检查的资源 ID
		Boolean foundValidResource = false;
		while (!foundValidResource) {
			// 检查限额
			if (checkLimitData(receiveResources, depositOrderEntity.getReceiptAmount())) {
				foundValidResource = true; // 找到有效的支付资源
				break; // 退出循环
			}
			// 如果没有找到有效资源，保存已检查的 ID
			Long currentId = receiveResources.get(0).getId();
			checkedIds.add(currentId);
			// 获取下一个资源，排除已检查的资源
			receiveResources = receiveResourceService.getByChannelId(channelConfigEntity.getId(), checkedIds);
			// 检查是否还有资源可检查
			if (CollectionUtils.isEmpty(receiveResources)) {
				break; // 退出循环
			}
		}
		// 如果找到了有效资源，获取支付信息
		ReceiveResource receiveResource = null;
		if (foundValidResource) {
			receiveResource = getReceiveResource(receiveResources);
		} else {
			// 报错处理
			throw new IllegalArgumentException(I18nUtil.language("payment.amount.limit"));
		}
		return receiveResource;
	}

	/**
	 * 平台USD手续费
	 *
	 * @param channelConfigEntity
	 * @param baseOrderAmount
	 * @return
	 */
	private BigDecimal getChannelHandlingFee(ChannelConfigEntity channelConfigEntity, BigDecimal baseOrderAmount) {
		try {
			//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
			BigDecimal baseHandlingFee = channelConfigEntity.getChannelSingleFixedFee().add(channelConfigEntity.getChannelTradePercentageFee().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN));
			if (baseHandlingFee.compareTo(channelConfigEntity.getChannelSingleLeastFee()) < 0) {
				baseHandlingFee = channelConfigEntity.getChannelSingleLeastFee();
			}
			return baseHandlingFee;
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}

	private BigDecimal getChannelHandlingFee(DepositOrderEntity depositOrderEntity, BigDecimal baseOrderAmount) {
		try {
			//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
			BigDecimal baseHandlingFee = depositOrderEntity.getChannelSingleFixedFee().add(depositOrderEntity.getChannelTradePercentageFee().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN));
			if (baseHandlingFee.compareTo(depositOrderEntity.getChannelSingleLeastFee()) < 0) {
				baseHandlingFee = depositOrderEntity.getChannelSingleLeastFee();
			}
			return baseHandlingFee;
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}


	/**
	 * 手续费
	 *
	 * @param depositOrderEntity
	 * @param baseOrderAmount
	 * @return
	 */
	private BigDecimal getBaseHandlingFee(DepositOrderEntity depositOrderEntity, BigDecimal baseOrderAmount) {
		try {
			//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
			BigDecimal baseHandlingFee = depositOrderEntity.getUserSingleFixedFee().add(depositOrderEntity.getUserTradePercentageFee().multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN));
			if (baseHandlingFee.compareTo(depositOrderEntity.getUserSingleLeastFee()) < 0) {
				baseHandlingFee = depositOrderEntity.getUserSingleLeastFee();
			}
			return baseHandlingFee;
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}


	/**
	 * 限额校验
	 *
	 * @param receiveResources
	 * @param receiptAmount
	 */
	private Boolean checkLimitData(List<ReceiveResource> receiveResources, BigDecimal receiptAmount) {
		BigDecimal rate = BigDecimal.valueOf(0.9);
		ReceiveResource receiveResource = receiveResources.get(0);
		ReceiveResouceDTO receiveResouceDTO = new ReceiveResouceDTO();
		BeanUtils.copyProperties(receiveResource, receiveResouceDTO);
		receiveResouceDTO.setChannelId(receiveResource.getChannelId());
		receiveResouceDTO.setAddress(receiveResource.getAccount());
		BigDecimal dayAmount = BigDecimal.ZERO;
		BigDecimal totalAmount = BigDecimal.ZERO;
		//总限额
		if (receiveResource.getTotalLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
			totalAmount = baseMapper.selectByTotalDepositOrderAmount(receiveResouceDTO);
			totalAmount = totalAmount == null ? BigDecimal.ZERO : totalAmount;
			totalAmount = totalAmount.add(receiptAmount);
		}
		//日限额
		if (receiveResource.getDayLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
			receiveResouceDTO.setStartTime(DateUtil.getCurrentDayStartTime());
			receiveResouceDTO.setEndTime(DateUtil.getCurrentDayEndTime());
			dayAmount = baseMapper.selectByTotalDepositOrderAmount(receiveResouceDTO);
			dayAmount = dayAmount == null ? BigDecimal.ZERO : dayAmount;
			dayAmount = dayAmount.add(receiptAmount);
		}
		//达到日限额或者总限额90%
		if (receiveResource.getDayLimitAmount().compareTo(BigDecimal.ZERO) > 0 || receiveResource.getTotalLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
			if (receiveResource.getDayLimitAmount().multiply(rate).compareTo(dayAmount) < 0 || receiveResource.getTotalLimitAmount().multiply(rate).compareTo(totalAmount) < 0) {
				return Boolean.FALSE;
			}
		}
		return Boolean.TRUE;
	}

	private BigDecimal getPaymentAmount(ChannelConfigEntity channelConfigEntity, DepositOrderAddDTO depositOrderAddDTO) {
		try {
			BigDecimal orderAmount = depositOrderAddDTO.getBaseOrderAmount();
			//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
			BigDecimal baseHandlingFee = channelConfigEntity.getChannelSingleFixedFee().add(channelConfigEntity.getUserTradePercentageFee().multiply(orderAmount).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN));
			if (baseHandlingFee.compareTo(channelConfigEntity.getChannelSingleLeastFee()) < 0) {
				baseHandlingFee = channelConfigEntity.getChannelSingleLeastFee();
			}
			//汇差收取
			BigDecimal userDifferenceFee = channelConfigEntity.getUserExchangeDifferencePercentage().multiply(depositOrderAddDTO.getBaseOrderAmount()).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
			BigDecimal baseFee = orderAmount.add(baseHandlingFee).add(userDifferenceFee);
			BigDecimal exchangeRate = exchangeRateService.getById(channelConfigEntity.getExchangeRateId()).getExchangeRatio();
			BigDecimal fee = baseFee.multiply(exchangeRate);
			return fee;
		} catch (Exception e) {
			return BigDecimal.ZERO;
		}
	}


	private ReceiveResource getReceiveResource(List<ReceiveResource> receiveResources) {
		ReceiveResource receiveResource = receiveResources.get(0);
		receiveResource.setStatus(ReceiveEnum.OCCUPY);
		receiveResourceService.updateById(receiveResource);
		return receiveResource;
	}

	private DepositOrderEntity getDepositOrderByParam(DepositOrderAddDTO depositOrderVO) {
		QueryWrapper<DepositOrderEntity> queryOrderWrapper = new QueryWrapper<>();
		queryOrderWrapper.eq("channel_id", depositOrderVO.getChannelId());
		Assert.notNull(depositOrderVO.getTradeAccountId(), "请选择转入交易账户");
		queryOrderWrapper.eq("trade_account_id", depositOrderVO.getTradeAccountId());
		queryOrderWrapper.eq("user_id", AuthUtil.getUserId());
		queryOrderWrapper.eq("release_status", 1);
		DepositOrderEntity depositOrderEntityQry = super.getOne(queryOrderWrapper);
		return depositOrderEntityQry;
	}

	public DepositOrderEntity getOtcDepositOrderByParam(DepositOrderAddDTO depositOrderVO) {
		QueryWrapper<DepositOrderEntity> queryOrderWrapper = new QueryWrapper<>();
		queryOrderWrapper.eq("channel_id", depositOrderVO.getChannelId());
		Assert.notNull(depositOrderVO.getTradeAccountId(), "请选择转入交易账户");
		queryOrderWrapper.eq("trade_account_id", depositOrderVO.getTradeAccountId());
		queryOrderWrapper.eq("user_id", AuthUtil.getUserId());

		queryOrderWrapper.eq("release_status", ReleaseStatusEnum.OCCUPY.getStatus());
		DepositOrderEntity depositOrderEntityQry = super.getOne(queryOrderWrapper);
		return depositOrderEntityQry;
	}


	@Override
	public void updateOrdertatus(String param) {
		QueryWrapper<DepositOrderEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", DOrdrderSatusEnum.WAIT.getStatus());
		queryWrapper.eq("is_deleted", 0);
		List<DepositOrderEntity> depositOrderEntityList = baseMapper.selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(depositOrderEntityList)) {
			depositOrderEntityList.forEach(depositOrderEntity -> {
				//钱包地址过期处理
				if (DateUtil.isMoreThanMinutesAgo(depositOrderEntity.getCreateTime(), time)) {
					//更新订单状态为已失效
					if (depositOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.CHAIN)) {
						//更新充值钱包地址为可用
						updateOrderData(depositOrderEntity);
					} else if (depositOrderEntity.getPaymentType().equals(ChanelPaymentTypeEnum.OTC) && depositOrderEntity.getReleaseStatus().intValue() == 1) {
						//释放收款资源
						if (depositOrderEntity.getCertificateStatus().getStatus().equals(CertificateSatusEnum.NOSUBMIT.getStatus())) {
							QueryWrapper<ReceiveResource> receiveResourceQueryWrapper = new QueryWrapper<>();
							receiveResourceQueryWrapper.eq("channel_id", depositOrderEntity.getChannelId());
							receiveResourceQueryWrapper.eq("account", depositOrderEntity.getAddress());
							ReceiveResource receiveResource = receiveResourceService.getOne(receiveResourceQueryWrapper);
							receiveResource.setStatus(ReceiveEnum.IDLE);
							log.info("{}资源更新结果updateOrdertatus={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), true);
							receiveResourceService.saveOrUpdate(receiveResource);
							depositOrderEntity.setReleaseStatus(2);
							super.saveOrUpdate(depositOrderEntity);
						}
					}
				}
			});
		}
	}

	@Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
	private void updateOrderData(DepositOrderEntity depositOrderEntity) {
		QueryWrapper<RechargeAddressEntity> queryWrapperAddress = new QueryWrapper<>();
		queryWrapperAddress.eq("address", depositOrderEntity.getAddress());
		queryWrapperAddress.eq("channel_no", depositOrderEntity.getChannelNo());
		queryWrapperAddress.eq("status", 1);
		RechargeAddressEntity rechargeAddressEntity = rechargeAddressService.getOne(queryWrapperAddress);
		rechargeAddressEntity.setStatus(0);
		rechargeAddressService.updateById(rechargeAddressEntity);
		depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
		//钱包地址释放
		depositOrderEntity.setReleaseStatus(2);
		super.saveOrUpdate(depositOrderEntity);
	}

	/**
	 * 订单创建时间超过24小时没处理的更新为失败
	 *
	 * @param param
	 */
	@Override
	public void updateOtcOrdertatus(String param) {
		Date fourHoursAgo = DateUtil.offsetMinute(new Date(), 1440);
		//log.info("24小时以前的时间={}", fourHoursAgo);
		UpdateWrapper<DepositOrderEntity> updateWrapper = new UpdateWrapper<>();
		updateWrapper.eq("status", DOrdrderSatusEnum.WAIT.getStatus())
			.eq("payment_type", ChanelPaymentTypeEnum.OTC.getStatus())
			.eq("is_deleted", 0)
			.le("create_time", fourHoursAgo)
			.set("status", DOrdrderSatusEnum.FAIL.getStatus());
		int updatedRows = baseMapper.update(updateWrapper);
		//log.info("更新数据={}", updatedRows);
	}

	@Override
	public DepositOrderDetailVO getByOrderNo(String orderNo) {
		QueryWrapper<DepositOrderEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("status", Arrays.asList(1, 3));
		queryWrapper.eq("order_no", orderNo);
		DepositOrderEntity depositOrderEntity = super.getOne(queryWrapper);
		Assert.isTrue(depositOrderEntity != null && Objects.equals(depositOrderEntity.getUserId(), AuthUtil.getUserId()), I18nUtil.language("payment.deposit_order_not_found"));
		DepositOrderDetailVO depositOrderVO = new DepositOrderDetailVO();
		BeanUtils.copyProperties(depositOrderEntity, depositOrderVO);
		depositOrderVO.setReceiptAmount(depositOrderEntity.getBaseReceiptAmount());
		//转义订单金额
		depositOrderVO.setBaseOrderAmount(depositOrderEntity.getBaseReceiptAmount());
		//新兑换汇率(基准汇率*（1+汇差）
		BigDecimal exchangeDiffercnce = null != depositOrderEntity.getExchangeDifferencePercentage() ?
			depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
		BigDecimal userExchangeDifference = depositOrderEntity.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
		depositOrderVO.setExchangeRate(userExchangeDifference);
		return depositOrderVO;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void depositOrderHandler(CallbackRechargeLogDTO callbackRechargeLogDTO) {
		DepositOrderEntity depositOrderEntity = depositOrder(callbackRechargeLogDTO);
		if (depositOrderEntity == null || depositOrderEntity.getStatus() != DOrdrderSatusEnum.SUCCESS) {
			return;
		}
		//发送活动通知
		log.info("首充入金推送消息成功={}", com.alibaba.fastjson.JSON.toJSONString(depositOrderEntity));
		rabbitTemplate.convertAndSend(RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE, com.alibaba.fastjson.JSON.toJSONString(depositOrderEntity));

	}

	@Transactional(rollbackFor = Exception.class)
	public DepositOrderEntity depositOrder(CallbackRechargeLogDTO callbackRechargeLogDTO) {
		log.info("充值币开始处理数据入参={}", JSON.toJSON(callbackRechargeLogDTO));
        Assert.notNull(callbackRechargeLogDTO.getStatus(), "缺少充值回调状态");
        // Provider currency is a display name (for example USDT-ERC20); chain + token identify the asset.
        var callbackChannels = channelConfigService.list(new QueryWrapper<ChannelConfigEntity>()
            .eq("channel_menchant_no", callbackRechargeLogDTO.getPid())
            .eq("channel_no_value", callbackRechargeLogDTO.getChain_id())
            .eq("channel_token_id", callbackRechargeLogDTO.getToken_id()).eq("is_deleted", 0));
        Assert.isTrue(!CollectionUtils.isEmpty(callbackChannels), "到账通知未匹配项目币种配置");
        String callbackSymbol = callbackChannels.get(0).getSymbol();

        if (org.springframework.util.StringUtils.hasText(callbackRechargeLogDTO.getTxid())) {
            var previous = jdbc.queryForList("SELECT order_no FROM payment_deposit_receipt WHERE receipt_key = ?",
                String.class, receiptKey(callbackRechargeLogDTO));
            if (!previous.isEmpty()) return null;
            var historical = jdbc.queryForList("SELECT order_no FROM payment_deposit_order WHERE txid = ? "
                + "AND symbol = ? AND channel_no_value = ? AND status = ? LIMIT 1", String.class,
                callbackRechargeLogDTO.getTxid(), callbackSymbol, callbackRechargeLogDTO.getChain_id(),
                DOrdrderSatusEnum.SUCCESS.getStatus());
            if (!historical.isEmpty()) return null;
        }
        //充值回调成功更新充值成功
		QueryWrapper<DepositOrderEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", "1");
		queryWrapper.eq("address", callbackRechargeLogDTO.getAddress());
		queryWrapper.eq("release_status", ReleaseStatusEnum.OCCUPY);
		queryWrapper.in("channel_id", callbackChannels.stream().map(ChannelConfigEntity::getId).collect(Collectors.toList()));
		queryWrapper.eq("channel_no_value", callbackRechargeLogDTO.getChain_id());
		queryWrapper.last("FOR UPDATE");
		DepositOrderEntity depositOrderEntity = super.getOne(queryWrapper);
		//处理待支付状态的订单
		if (null == depositOrderEntity || depositOrderEntity.getStatus().getStatus().intValue() != DOrdrderSatusEnum.WAIT.getStatus().intValue()) {
			throw new IllegalArgumentException("到账通知未匹配有效入金订单，请人工核对");
		}
		ChannelConfigEntity callbackChannel = channelConfigService.getById(depositOrderEntity.getChannelId());
		Assert.isTrue(callbackChannel != null && Objects.equals(callbackChannel.getChannelMenchantNo(), callbackRechargeLogDTO.getPid())
            && Objects.equals(callbackChannel.getChannelTokenId(), callbackRechargeLogDTO.getToken_id()), "回调项目与订单不一致");
		Assert.isTrue(callbackRechargeLogDTO.getStatus() != null && (callbackRechargeLogDTO.getStatus() == 1 || callbackRechargeLogDTO.getStatus() == 2), "不支持的充值回调状态");
		if (callbackRechargeLogDTO.getStatus() == 2) {
			depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
			depositOrderEntity.setReleaseStatus(ReleaseStatusEnum.IDLE.getStatus());
			Assert.isTrue(super.updateById(depositOrderEntity), "入金订单更新失败");
			rechargeAddressService.update(new UpdateWrapper<RechargeAddressEntity>().eq("address", depositOrderEntity.getAddress())
				.eq("channel_no", depositOrderEntity.getChannelNo()).eq("wallet_id", PaymentValidation.walletId(callbackChannel)).set("status", 0));
			return null;
		}

        // An old receipt must never settle a later order using the same permanent address.
        PaymentValidation.depositTime(callbackRechargeLogDTO.getBlock_time(), depositOrderEntity.getCreateTime(), time);
		//入金兑换汇率(基准汇率*（1+汇差）
		BigDecimal exchangeDiffercnce = null != depositOrderEntity.getExchangeDifferencePercentage() ? depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
		BigDecimal exchangeRate = depositOrderEntity.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
		depositOrderEntity.setStatus(callbackRechargeLogDTO.getStatus() == 1 ? DOrdrderSatusEnum.SUCCESS : DOrdrderSatusEnum.FAIL);
		depositOrderEntity.setReceiptTime(new Date());
		depositOrderEntity.setChannelOrderNo(callbackRechargeLogDTO.getCid());
		BigDecimal orderAmount = new BigDecimal(callbackRechargeLogDTO.getAmount());
		Assert.isTrue(orderAmount.signum() > 0, "充值金额必须大于零");
		depositOrderEntity.setOrderAmount(orderAmount);
		//基准货币手续费
		//渠道到账金额法币转计价货币
		BigDecimal baseOrderAmount = orderAmount.divide(exchangeRate, 8, RoundingMode.DOWN);
		BigDecimal baseHandlingFee = getBaseHandlingFee(depositOrderEntity, baseOrderAmount);
		depositOrderEntity.setBaseHandlingFee(baseHandlingFee);
		depositOrderEntity.setHandlingFee(baseHandlingFee.multiply(exchangeRate));
		//汇差收取费用USD
		BigDecimal baseExchangeDifferenceAmount = (depositOrderEntity.getExchangeDifferencePercentage() == null ? BigDecimal.ZERO : depositOrderEntity.getExchangeDifferencePercentage()).multiply(baseOrderAmount).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN).setScale(8, RoundingMode.DOWN);
		//计算到账金额
		depositOrderEntity.setBaseReceiptAmount(baseOrderAmount.subtract(baseHandlingFee).setScale(8, RoundingMode.DOWN));
		//法币到账金额
		depositOrderEntity.setReceiptAmount(orderAmount);
		depositOrderEntity.setBaseOrderAmount(baseOrderAmount);
		depositOrderEntity.setExchangeDifferenceFee(baseExchangeDifferenceAmount);
		depositOrderEntity.setTxid(callbackRechargeLogDTO.getTxid());
		depositOrderEntity.setReleaseStatus(ReleaseStatusEnum.IDLE.getStatus());
		depositOrderEntity.setChannelHandlingFee(getChannelHandlingFee(depositOrderEntity, depositOrderEntity.getOrderAmount()));
		super.updateById(depositOrderEntity);
		//入金失败发送站内信
		if (depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.FAIL)) {
			sendMessage(depositOrderEntity);
		}
		//释放钱包地址
		QueryWrapper<RechargeAddressEntity> queryWrapperAddress = new QueryWrapper<>();
		queryWrapperAddress.eq("status", "1");
		queryWrapperAddress.eq("address", callbackRechargeLogDTO.getAddress());
		queryWrapperAddress.eq("channel_no", depositOrderEntity.getChannelNo());
		queryWrapperAddress.eq("wallet_id", PaymentValidation.walletId(callbackChannel));
		RechargeAddressEntity rechargeAddressEntity = rechargeAddressService.getOne(queryWrapperAddress);
		if (null != rechargeAddressEntity) {
			rechargeAddressEntity.setStatus(0);
			rechargeAddressService.saveOrUpdate(rechargeAddressEntity);
		}
		//查入金限额
		if (depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.SUCCESS)) {
			ChannelConfigEntity channelConfigEntity = channelConfigService.getById(depositOrderEntity.getChannelId());
			if (null != channelConfigEntity) {
				//小于充值最低限制同时扣除手续费后为负数，扣除手续费后最终入金金额是负数：标记订单入金金额为0，并标记失败；订单备注：扣除手续费后可入金金额小于0，如有疑问请联系客服
				if (baseOrderAmount.subtract(baseHandlingFee).compareTo(BigDecimal.ZERO) < 0) {
					//负数置为0
					depositOrderEntity.setBaseReceiptAmount(BigDecimal.ZERO);
					//depositOrderEntity.setBaseOrderAmount(BigDecimal.ZERO);
					//depositOrderEntity.setReceiptAmount(BigDecimal.ZERO);
					//depositOrderEntity.setOrderAmount(BigDecimal.ZERO);
					depositOrderEntity.setRemark("扣除手续费后可入金金额小于0，如有疑问请联系客服");
					depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
					super.updateById(depositOrderEntity);
					return null;
				} else if ((depositOrderEntity.getRequestedBaseAmount() == null ? baseOrderAmount : depositOrderEntity.getBaseReceiptAmount())
                    .compareTo(channelConfigEntity.getSingleAmountMin()) < 0 ||
                    (depositOrderEntity.getRequestedBaseAmount() == null ? baseOrderAmount : depositOrderEntity.getBaseReceiptAmount())
                    .compareTo(channelConfigEntity.getSingleAmountMax()) > 0) {
					//入金金额大于小于单笔入金限制；订单金额按实际金额修改，并标记失败；订单备注：入金金额超出限制范围，如有疑问请联系客服；
					depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
					depositOrderEntity.setRemark("入金金额超出限制范围，如有疑问请联系客服");
					super.updateById(depositOrderEntity);
					return null;
				}
			}
			//入金成功发送站内信
			sendMessage(depositOrderEntity);
		}
        Assert.hasText(callbackRechargeLogDTO.getTxid(), "到账通知缺少交易哈希");
        String receiptKey = receiptKey(callbackRechargeLogDTO);
        jdbc.update("INSERT INTO payment_deposit_receipt (receipt_key, order_no) VALUES (?, ?) "
            + "ON DUPLICATE KEY UPDATE receipt_key = receipt_key", receiptKey, depositOrderEntity.getOrderNo());
        String creditedOrder = jdbc.queryForObject("SELECT order_no FROM payment_deposit_receipt WHERE receipt_key = ? FOR UPDATE",
            String.class, receiptKey);
        Assert.isTrue(Objects.equals(creditedOrder, depositOrderEntity.getOrderNo()), "链上交易已关联其他入金订单，请人工核对");
		//结算手续费，上账USD
		PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
		payAccountChangeVO.setType(MoneyRecordsType.DEPOSIT);
		payAccountChangeVO.setAccountId(depositOrderEntity.getTradeAccountId());
		payAccountChangeVO.setMoney(depositOrderEntity.getBaseReceiptAmount());
		payAccountChangeVO.setRemark(depositOrderEntity.getRemark());
		payAccountChangeVO.setOrderNo(depositOrderEntity.getOrderNo());
		R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
		Assert.isTrue(booleanR != null && booleanR.isSuccess() && booleanR.getData() != null, I18nUtil.language("payment.service.error"));
		WsMsgVO wsMsgVO = new WsMsgVO();
		wsMsgVO.setUserId(depositOrderEntity.getUserId());
		Map<String, Object> result = new HashMap<>();
		result.put("status", depositOrderEntity.getStatus());
		result.put("orderNo", depositOrderEntity.getOrderNo());
		wsMsgVO.setData(JSON.toJSONString(result));
		wsMsgVO.setMsgType(WsMsg.DEPOSIT);
		wsMsgTypeService.sendMsgTypeMQTT(wsMsgVO);
		return depositOrderEntity;
	}


    private static String receiptKey(CallbackRechargeLogDTO callback) {
        return cn.hutool.crypto.digest.DigestUtil.sha256Hex(callback.getPid() + ":" + callback.getChain_id() + ":"
            + callback.getToken_id() + ":" + callback.getTxid() + ":" + callback.getAddress());
    }

	@Async
	private void sendMessage(DepositOrderEntity depositOrderEntity) {
		log.info("开始发送邮箱={},{}", JSON.toJSON(depositOrderEntity), smsOpen);
		String language = (String) redisTemplate.opsForValue().get(CacheKeys.USER_LANGUAGE_KEY + depositOrderEntity.getUserId());
		language = (language == null || language.trim().equals("")) ? "zh-TW" : language;
		JSONObject jsonParam = new JSONObject();
		jsonParam.put("userUid", depositOrderEntity.getAccount());
		jsonParam.put("money", depositOrderEntity.getBaseReceiptAmount());
		jsonParam.put("status", depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.SUCCESS) ? I18nUtil.languageStr("crm.audit.kyc.status.suc", language) : I18nUtil.language("crm.audit.kyc.status.fail", language));
		TemplateMessageVO templateMessage = new TemplateMessageVO(depositOrderEntity.getUserId(), MessagePushEnum.DEPOSIT.getCode(), jsonParam.toJSONString());
		rabbitTemplate.convertAndSend(RabbitMqConstant.MESSAGE_SEND_TEMPLATE_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateMessage));
		User user = userClient.userInfoById(depositOrderEntity.getUserId()).getData();
		log.info("用户信息={}", JSON.toJSON(user));
		if (!StringUtils.isEmpty(user.getEmail())) {
			TemplateEmailVO templateEmail = new TemplateEmailVO(user.getEmail(), MessagePushEnum.DEPOSIT.getCode(), jsonParam.toJSONString(), null);
			if (smsOpen) {
				rabbitTemplate.convertAndSend(RabbitMqConstant.EMAIL_SEND_EMAIL_QUEUE, com.alibaba.fastjson.JSON.toJSONString(templateEmail));
				log.info("入金邮件发送成功={}", user.getEmail());
			}
		}

	}

	@Resource
	private IUserClient userClient;

	private BigDecimal getBaseHandlingFee(DepositOrderEntity depositOrderEntity) {
		//计费手续费，单笔收费+交易百分比（固定USD)，如果小于，用最低的
		BigDecimal userSingleFixedFee = depositOrderEntity.getUserSingleFixedFee();
		BigDecimal fee = userSingleFixedFee.add(depositOrderEntity.getUserTradePercentageFee().multiply(depositOrderEntity.getBaseOrderAmount()).divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN));
		if (fee.compareTo(depositOrderEntity.getUserSingleLeastFee()) < 0) {
			return depositOrderEntity.getUserSingleLeastFee();
		}
		return fee;
	}

	@Override
	public Page<DepositOrderCPageVO> depositCrmOrderPageList(DepositOrderReqDTO depositOrderReqDTO) {
		Query query = new Query();
		BeanUtils.copyProperties(depositOrderReqDTO, query);
		IPage<DepositOrderCPageVO> page = Condition.getPage(query);
		List<DepositOrderCPageVO> depositOrderCPageVOList = baseMapper.selectDepositUerOrderPage(page, depositOrderReqDTO);
		if (!CollectionUtils.isEmpty(depositOrderCPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = depositOrderCPageVOList.stream().map(DepositOrderCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			depositOrderCPageVOList.forEach(depositOrderCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(depositOrderCPageVO.getUserId());
				depositOrderCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(depositOrderCPageVO.getUserId());
				if (null != kycAuthEntity) {
					depositOrderCPageVO.setLastName(kycAuthEntity.getLastName());
					depositOrderCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
			});
		}
		page.setRecords(depositOrderCPageVOList);
		return (Page<DepositOrderCPageVO>) page;
	}

	@Override
	public Page<DepositOrderDetailCPageVO> depositOrderDetailPageList(DepositOrderDetailReqDTO depositOrderDetailReqDTO) {
		Query query = new Query();
		BeanUtils.copyProperties(depositOrderDetailReqDTO, query);
		IPage<DepositOrderDetailCPageVO> page = Condition.getPage(query);
		List<DepositOrderDetailCPageVO> depositOrderDetailCPageVOList = baseMapper.selectDepositOrderUserDetailPage(page, depositOrderDetailReqDTO);
		if (!CollectionUtils.isEmpty(depositOrderDetailCPageVOList)) {
			//拼装渠道信息
			List<Long> userIdList = depositOrderDetailCPageVOList.stream().map(DepositOrderDetailCPageVO::getUserId).collect(Collectors.toList());
			R<List<OperationChannelRelayionVO>> channelUserListR = operationChannelClient.getChannelListByUserIdList(userIdList);
			List<OperationChannelRelayionVO> operationChannelRelayionVOS = channelUserListR.getData();
			Map<Long, Long> resultMap = new HashMap<>();
			mappingOperationChannelUser(operationChannelRelayionVOS, resultMap);
			//拼装用户信息
			R<UserDetailVO> userDetailVOR = clientService.getUserDetailList(userIdList);
			Map<Long, Object> userKycInfoMap = new HashMap<>();
			mappingUserKycInfo(userDetailVOR.getData(), userKycInfoMap);
			Map<Long, Object> userInfoMap = new HashMap<>();
			mappingUserInfo(userDetailVOR.getData(), userInfoMap);
			depositOrderDetailCPageVOList.forEach(depositOrderDetailCPageVO -> {
				//获取用户渠道
				Long channelId = resultMap.get(depositOrderDetailCPageVO.getUserId());
				depositOrderDetailCPageVO.setChannelId(null != channelId ? channelId : null);
				//获取用户KYC信息
				KycAuthEntity kycAuthEntity = (KycAuthEntity) userKycInfoMap.get(depositOrderDetailCPageVO.getUserId());
				if (null != kycAuthEntity) {
					depositOrderDetailCPageVO.setLastName(kycAuthEntity.getLastName());
					depositOrderDetailCPageVO.setFirstName(kycAuthEntity.getFirstName());
				}
				//获取用户基础信息
				User user = (User) userInfoMap.get(depositOrderDetailCPageVO.getUserId());
				if (null != user) {
					depositOrderDetailCPageVO.setPhone(user.getPhone());
					depositOrderDetailCPageVO.setEmail(user.getEmail());
					depositOrderDetailCPageVO.setRegTime(user.getCreateTime());
				}
			});
		}
		return (Page<DepositOrderDetailCPageVO>) page.setRecords(depositOrderDetailCPageVOList);
	}

	@Override
	public List<DwReportVO> getDwReportData(DwReportReqDTO dwReportReqDTO) {
		return baseMapper.getDwReportData(dwReportReqDTO);
	}


	@Override
	public IPage<DepositOrderReviewPageVO> depositOrderReviewListPage(IPage<DepositOrderReviewPageVO> page, DepositOrderReviewQueryDTO depositOrderReviewQueryDTO) {
		depositOrderReviewQueryDTO.setStatus(1);
		List<DepositOrderReviewPageVO> depositOrderReviewPageVOList = baseMapper.depositOrderReviewListPage(page, depositOrderReviewQueryDTO);
		if (!CollectionUtils.isEmpty(depositOrderReviewPageVOList)) {
			depositOrderReviewPageVOList.forEach(depositOrderReviewPageVO -> {
				depositOrderReviewPageVO.setResouceAccount(depositOrderReviewPageVO.getAddress());
				depositOrderReviewPageVO.setReceiptAmount(null != depositOrderReviewPageVO.getReceiptAmount() ? depositOrderReviewPageVO.getReceiptAmount().setScale(2, RoundingMode.DOWN) : BigDecimal.ZERO);
				//新兑换汇率(基准汇率*（1+汇差）
				BigDecimal exchangeDiffercnce = null != depositOrderReviewPageVO.getExchangeDifferencePercentage() ?
					depositOrderReviewPageVO.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN) : BigDecimal.ZERO.divide(BigDecimal.valueOf(100), RoundingMode.DOWN);
				BigDecimal userExchangeDifference = depositOrderReviewPageVO.getExchangeRate().multiply((BigDecimal.valueOf(1).add(exchangeDiffercnce)));
				depositOrderReviewPageVO.setExchangeRate(userExchangeDifference);
				//订单金额转义成到账金额
				depositOrderReviewPageVO.setBaseOrderAmount(depositOrderReviewPageVO.getBaseReceiptAmount());
			});
		}
		page.setRecords(depositOrderReviewPageVOList);
		return page;
	}

	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_ACCOUNT, param = "#depositOrderReviewDTO.id")
	@Transactional(rollbackFor = Exception.class)
	public Boolean approval(DepositOrderReviewDTO depositOrderReviewDTO) {
		log.info("入金审核入参={}", JSON.toJSON(depositOrderReviewDTO));
		DepositOrderEntity depositOrderEntityQry = super.getById(depositOrderReviewDTO.getId());
		if (depositOrderEntityQry.getStatus().equals(DOrdrderSatusEnum.SUCCESS)) {
			return Boolean.TRUE;
		}
		DepositOrderEntity depositOrderEntity = super.getById(depositOrderReviewDTO.getId());
		depositOrderEntity.setCertificateStatus(depositOrderReviewDTO.getCertificateStatus());
		depositOrderEntity.setCertificateUrl(depositOrderReviewDTO.getCertificateUrl());
		depositOrderEntity.setRemark(depositOrderReviewDTO.getRemark());
		//审核通过
		if (depositOrderReviewDTO.getCertificateStatus().equals(CertificateSatusEnum.PASS)) {
			//结算手续费，上账USD
			PayAccountChangeVO payAccountChangeVO = new PayAccountChangeVO();
			payAccountChangeVO.setType(MoneyRecordsType.DEPOSIT);
			payAccountChangeVO.setAccountId(depositOrderEntityQry.getTradeAccountId());
			//实际到账金额
			BigDecimal baseReceiptAmount = BigDecimal.ZERO;
			BigDecimal baseHandlingFee = BigDecimal.ZERO;
			//实际金额换汇
			BigDecimal userExchangeDifferencePercentage = depositOrderEntity.getExchangeRate().multiply(BigDecimal.valueOf(1).add(depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN)));
			BigDecimal receiptAmount = depositOrderEntity.getReceiptAmount().setScale(2, RoundingMode.DOWN);
			BigDecimal actualAmount = depositOrderReviewDTO.getActualAmount().setScale(2, RoundingMode.DOWN);
			if (actualAmount.compareTo(receiptAmount) != 0) {
				BigDecimal baseOrderAmount = depositOrderReviewDTO.getActualAmount().divide(userExchangeDifferencePercentage, 8, RoundingMode.DOWN);
				baseHandlingFee = this.getBaseHandlingFee(depositOrderEntity, baseOrderAmount);
				baseReceiptAmount = getBaseActualAmount(depositOrderEntity, depositOrderReviewDTO.getActualAmount());
			} else if (actualAmount.compareTo(receiptAmount) == 0) {
				//值相等用原来的值
				baseReceiptAmount = depositOrderEntity.getBaseReceiptAmount();
				baseHandlingFee = depositOrderEntity.getBaseHandlingFee();
			}
			depositOrderEntity.setStatus(DOrdrderSatusEnum.SUCCESS);
			depositOrderEntity.setReceiptTime(new Date());
			//这里的到账金额法币实际是支付金额，相当于链的渠道实收金额
			depositOrderEntity.setReceiptAmount(depositOrderReviewDTO.getActualAmount());
			//到账金额这里是页面输入的订单金额，比如入单100,手续费5块，用户给105
			depositOrderEntity.setBaseOrderAmount(baseReceiptAmount.add(baseHandlingFee));
			depositOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
			//渠道转入的法币金额
			depositOrderEntity.setOrderAmount(depositOrderReviewDTO.getActualAmount());
			//客户手续费
			depositOrderEntity.setBaseHandlingFee(baseHandlingFee);
			depositOrderEntity.setHandlingFee(baseHandlingFee.multiply(userExchangeDifferencePercentage));
			//渠道手续费
			depositOrderEntity.setChannelHandlingFee(getChannelHandlingFee(depositOrderEntity, depositOrderReviewDTO.getActualAmount()));
			//释放收款资源
			receiveResourceService.releaseResources(depositOrderEntity);
			depositOrderEntity.setReleaseStatus(ReleaseStatusEnum.IDLE.getStatus());
			depositOrderEntity.setUpdateTime(new Date());
			log.info("入金审核结果={}", JSON.toJSON(depositOrderEntity));
			super.saveOrUpdate(depositOrderEntity);
			//限额逻辑处理
			ChannelConfigEntity channelConfigEntity = channelConfigService.getById(depositOrderEntity.getChannelId());
			if (null != channelConfigEntity) {
				//小于充值最低限制同时扣除手续费后为负数，扣除手续费后最终入金金额是负数：标记订单入金金额为0，并标记失败；订单备注：扣除手续费后可入金金额小于0，如有疑问请联系客服
				if (depositOrderEntity.getBaseOrderAmount().subtract(baseHandlingFee).compareTo(BigDecimal.ZERO) < 0) {
					//负数置为0
					depositOrderEntity.setBaseReceiptAmount(BigDecimal.ZERO);
					//depositOrderEntity.setBaseOrderAmount(BigDecimal.ZERO);
					//depositOrderEntity.setReceiptAmount(BigDecimal.ZERO);
					//depositOrderEntity.setOrderAmount(BigDecimal.ZERO);
					depositOrderEntity.setRemark("扣除手续费后可入金金额小于0，如有疑问请联系客服");
					depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
					super.updateById(depositOrderEntity);
					return Boolean.TRUE;
				} else if (depositOrderEntity.getBaseOrderAmount().compareTo(channelConfigEntity.getSingleAmountMin()) < 0 ||
					depositOrderEntity.getBaseOrderAmount().compareTo(channelConfigEntity.getSingleAmountMax()) > 0) {
					//入金金额大于小于单笔入金限制；订单金额按实际金额修改，并标记失败；订单备注：入金金额超出限制范围，如有疑问请联系客服；
					depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
					depositOrderEntity.setRemark("入金金额超出限制范围，如有疑问请联系客服");
					super.updateById(depositOrderEntity);
					return Boolean.TRUE;
				}
			}
			//上账金额
			payAccountChangeVO.setMoney(baseReceiptAmount);
			payAccountChangeVO.setRemark(depositOrderEntity.getRemark());
			payAccountChangeVO.setOrderNo(depositOrderEntity.getOrderNo());
			log.info("入金审核上账入参={}", JSON.toJSON(payAccountChangeVO));
			R<AccountEntity> booleanR = accountClient.payAccountChange(payAccountChangeVO);
			log.info("入金审核上账结果={}", JSON.toJSON(booleanR));
			Assert.isTrue(booleanR != null && booleanR.isSuccess() && booleanR.getData() != null, I18nUtil.language("payment.service.error"));
			depositOrderEntity.setBaseReceiptAmount(baseReceiptAmount);
			sendMessage(depositOrderEntity);
		} else if (depositOrderReviewDTO.getCertificateStatus().equals(CertificateSatusEnum.FAIL)) {
			depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
			//释放收款资源
			receiveResourceService.releaseResources(depositOrderEntity);
			depositOrderEntity.setReleaseStatus(2);
			depositOrderEntity.setUpdateTime(new Date());
			log.info("入金审核结果={}", JSON.toJSON(depositOrderEntity));
			super.saveOrUpdate(depositOrderEntity);
			sendMessage(depositOrderEntity);
			return Boolean.TRUE;
		}
		WsMsgVO wsMsgVO = new WsMsgVO();
		wsMsgVO.setUserId(depositOrderEntity.getUserId());
		Map<String, Object> result = new HashMap<>();
		result.put("status", depositOrderEntity.getStatus());
		result.put("orderNo", depositOrderEntity.getOrderNo());
		wsMsgVO.setData(JSON.toJSONString(result));
		wsMsgVO.setMsgType(WsMsg.DEPOSIT);
		wsMsgTypeService.sendMsgTypeMQTT(wsMsgVO);
		//发送活动通知
		log.info("首充入金推送消息成功={}", com.alibaba.fastjson.JSON.toJSONString(depositOrderEntity));
		rabbitTemplate.convertAndSend(RabbitMqConstant.FIRST_DEPOSIT_ACTIVITY_QUEUE, com.alibaba.fastjson.JSON.toJSONString(depositOrderEntity));
		return Boolean.TRUE;
	}


	/**
	 * 实际转入金额
	 * 基准货币金额 = (实际转入金额 / (基准汇率*（1+汇差） )  )
	 * 入账金额 = 基准货币金额 -（手续费计算判断公式）
	 *
	 * @param depositOrderEntity
	 * @param actualAmount
	 * @return
	 */
	private BigDecimal getBaseActualAmount(DepositOrderEntity depositOrderEntity, BigDecimal actualAmount) {
		BigDecimal exchangeDiffercnce = BigDecimal.valueOf(1).add(depositOrderEntity.getExchangeDifferencePercentage().divide(BigDecimal.valueOf(100), 8, RoundingMode.DOWN));
		BigDecimal userExchangeDifferencePercentage = depositOrderEntity.getExchangeRate().multiply(exchangeDiffercnce);
		BigDecimal baseOrderAmount = actualAmount.divide(userExchangeDifferencePercentage, 8, RoundingMode.DOWN);
		BigDecimal baseReceiptAmount = baseOrderAmount.subtract(this.getBaseHandlingFee(depositOrderEntity, baseOrderAmount));
		return baseReceiptAmount;
	}


	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean submitCertificate(DepositOrderCertificateAddDTO depositOrderAddDTO) {
		log.info("客户端提交入金凭证入参={}", JSON.toJSON(depositOrderAddDTO));
		DepositOrderEntity depositOrderEntity = super.getById(depositOrderAddDTO.getId());
		Assert.isTrue(depositOrderEntity != null && Objects.equals(depositOrderEntity.getUserId(), AuthUtil.getUserId()), "入金订单不存在");
		depositOrderEntity.setCertificateStatus(CertificateSatusEnum.SUBMIT);
		depositOrderEntity.setCertificateUrl(depositOrderAddDTO.getCertificateUrl());
		//释放收款资源,如果超时未提交，可能是释放了，就不需要再释放了
		if (!DateUtil.isMoreThanMinutesAgo(depositOrderEntity.getCreateTime(), time)) {
			Boolean result = receiveResourceService.releaseResources(depositOrderEntity);
			Assert.isTrue(result);
		}
		depositOrderEntity.setReleaseStatus(2);
		return super.saveOrUpdate(depositOrderEntity);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.CANNCEL_DEPOSITORDER, param = "#depositOrderCancelDTO.id")
	public Boolean cancelDepositOrdder(DepositOrderCancelDTO depositOrderCancelDTO) {
		log.info("取消订单入参={}", JSON.toJSON(depositOrderCancelDTO));
		DepositOrderEntity depositOrderEntity = super.getOne(new QueryWrapper<DepositOrderEntity>().eq("id", depositOrderCancelDTO.getId()).last("FOR UPDATE"));
		Assert.isTrue(depositOrderEntity != null && Objects.equals(depositOrderEntity.getUserId(), AuthUtil.getUserId()), "入金订单不存在");
		//成功或者失败的不能再取消
		if (depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.FAIL) || depositOrderEntity.getStatus().equals(DOrdrderSatusEnum.SUCCESS)) {
			return Boolean.TRUE;
		}
		depositOrderEntity.setStatus(DOrdrderSatusEnum.FAIL);
		String countKey = KeyConstant.ORDER_KEY_PREFIX + KeyConstant.CANCEL_COUNT + depositOrderEntity.getChannelNoValue() + depositOrderEntity.getUserId();
		//当天取消三次不能再选择该渠道
		long count = redisTemplate.opsForValue().increment(countKey, 1).longValue();
		if (count == 1) {
			// 计算到下一个0点的时间
			LocalDateTime now = LocalDateTime.now();
			LocalDateTime midnight = now.toLocalDate().plusDays(1).atStartOfDay();
			long secondsUntilMidnight = java.time.Duration.between(now, midnight).getSeconds();
			// 设置过期时间到下一个0点
			redisTemplate.expire(countKey, secondsUntilMidnight, TimeUnit.SECONDS);
		}
		//释放收款资源
		receiveResourceService.releaseResources(depositOrderEntity);
		depositOrderEntity.setReleaseStatus(2);
		return super.saveOrUpdate(depositOrderEntity);
	}

	@Override
	public BigDecimal getTotalOrderAmount(ReceiveResouceDTO receiveResouceDTO) {
		return baseMapper.selectByTotalDepositOrderAmount(receiveResouceDTO);
	}

	/**
	 * 凌晨更新一次日限制自动停用状态
	 *
	 * @param param
	 */
	@Override
	public void updateResourceStatus(String param) {
		QueryWrapper<ReceiveResource> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 3);
		queryWrapper.eq("is_deleted", 0);
		List<ReceiveResource> receiveResourceList = receiveResourceService.list(queryWrapper);
		if (!CollectionUtils.isEmpty(receiveResourceList)) {
			receiveResourceList.forEach(receiveResource -> {
				if (receiveResource.getStatus().equals(ReceiveEnum.AUTOSTOP.getStatus())) {
					ReceiveResouceDTO receiveResouceDTO = new ReceiveResouceDTO();
					receiveResouceDTO.setChannelId(receiveResource.getChannelId());
					receiveResouceDTO.setAddress(receiveResource.getAccount());
					receiveResouceDTO.setStartTime(DateUtil.getCurrentDayStartTime());
					receiveResouceDTO.setEndTime(DateUtil.getCurrentDayEndTime());
					BigDecimal dayAmount = getTotalOrderAmount(receiveResouceDTO);
					//没达到日限额则空闲
					if (receiveResource.getDayLimitAmount().multiply(BigDecimal.valueOf(0.9)).compareTo(dayAmount) > 0) {
						receiveResource.setStatus(ReceiveEnum.IDLE);
						log.info("{}资源更新结果updateResourceStatus={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), true);
						receiveResourceService.saveOrUpdate(receiveResource);
					}
				}
			});
		}
	}

	@Override
	public OrderDetailVO getOrderDetail(OrderSearchDTO orderSearchDTO) {
		OrderDetailVO depositOrderVO = new OrderDetailVO();
		if (!StringUtils.isEmpty(orderSearchDTO.getChannelId())) {
			DepositOrderAddDTO depositOrderAddDTO = new DepositOrderAddDTO();
			depositOrderAddDTO.setUserId(AuthUtil.getUserId());
			depositOrderAddDTO.setChannelId(orderSearchDTO.getChannelId());
			depositOrderAddDTO.setTradeAccountId(orderSearchDTO.getTradeAccountId());
			DepositOrderEntity depositOrderEntityQry = this.getOtcDepositOrderByParam(depositOrderAddDTO);
			if (null != depositOrderEntityQry) {
				BeanUtils.copyProperties(depositOrderEntityQry, depositOrderVO);
				//订单金额转义为到账金额
				depositOrderVO.setBaseOrderAmount(depositOrderEntityQry.getBaseReceiptAmount());
				depositOrderVO.setCanncelOrderTime(time);
			}
		} else if (!StringUtils.isEmpty(orderSearchDTO.getId())) {
			DepositOrderEntity depositOrderEntity = super.getById(orderSearchDTO.getId());
			Assert.isTrue(depositOrderEntity != null && Objects.equals(depositOrderEntity.getUserId(), AuthUtil.getUserId()), I18nUtil.language("payment.deposit_order_not_found"));
			BeanUtils.copyProperties(depositOrderEntity, depositOrderVO);
			depositOrderVO.setCanncelOrderTime(time);
			depositOrderVO.setBaseOrderAmount(depositOrderEntity.getBaseReceiptAmount());
			depositOrderVO.setBankCard(depositOrderEntity.getAddress());
		}
		return depositOrderVO;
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

}
