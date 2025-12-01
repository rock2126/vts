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

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cregis.core.client.CregisClient;
import com.cregis.core.model.AddressInner;
import com.cregis.core.model.ProjectAddress;
import com.cregis.core.model.Result;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IDictClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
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
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.feign.IClient;
import org.trade.crm.vo.UserDetailVO;
import org.trade.operation.feign.IOperationChannelClient;
import org.trade.operation.util.DateUtil;
import org.trade.operation.vo.OperationChannelRelayionVO;
import org.trade.payment.constant.PaymentLockConstant;
import org.trade.payment.dto.*;
import org.trade.payment.entity.*;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.NumberType;
import org.trade.payment.enums.ReceiveEnum;
import org.trade.payment.enums.ResourceTypeEnum;
import org.trade.payment.excel.DepositOrderExcel;
import org.trade.payment.mapper.DepositOrderMapper;
import org.trade.payment.mapper.ReceiveResourceMapper;
import org.trade.payment.service.*;
import org.trade.payment.util.NumbersUtils;
import org.trade.payment.util.QRCodeGenerator;
import org.trade.payment.vo.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Slf4j
public class ReceiveResourceServiceImpl extends ServiceImpl<ReceiveResourceMapper, ReceiveResource> implements IReceiveResourceService {

	@Resource
	private IChannelConfigService channelConfigService;

	@Resource
	@Lazy
	private IDepositOrderService depositOrderService;


	@Override
	public IPage<ReceiveResourcePageVO> receiveResourceListPage(IPage<ReceiveResourcePageVO> page, ReceiveResourceQueryDTO receiveResourceQueryDTO) {
		receiveResourceQueryDTO.setStartTime(DateUtil.getCurrentDayStartTime());
		receiveResourceQueryDTO.setEndTime(DateUtil.getCurrentDayEndTime());
		List<ReceiveResourcePageVO> receiveResourcePageVOList = baseMapper.selectReceiveResourcePage(page, receiveResourceQueryDTO);
		if (!CollectionUtils.isEmpty(receiveResourcePageVOList)) {
			receiveResourcePageVOList.forEach(receiveResourcePageVO -> {
				receiveResourcePageVO.setTotalAmount(null != receiveResourcePageVO.getTotalAmount() ? receiveResourcePageVO.getTotalAmount().setScale(2, RoundingMode.DOWN) : BigDecimal.ZERO);
				receiveResourcePageVO.setTodayAmount(null != receiveResourcePageVO.getTodayAmount() ? receiveResourcePageVO.getTodayAmount().setScale(2, RoundingMode.DOWN) : BigDecimal.ZERO);
			});
		}
		return page.setRecords(receiveResourcePageVOList);
	}

	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_ACCOUNT, param = "#receiveResourceAddDTO.userId")
	public Boolean saveReceiveResource(ReceiveResourceAddDTO receiveResourceAddDTO) {
		log.info("支付资源新增入参={}", JSON.toJSON(receiveResourceAddDTO));
		if (receiveResourceAddDTO.getChannelNoValue().contains(ResourceTypeEnum.BANK.getType())) {
			if (StringUtils.isEmpty(receiveResourceAddDTO.getBankName()) || StringUtils.isEmpty(receiveResourceAddDTO.getName())) {
				Assert.isTrue(false, I18nUtil.language("payment.resource.param"));
			}
		}
		ReceiveResource receiveResource = new ReceiveResource();
		receiveResource.setAccount(receiveResourceAddDTO.getAccount());
		receiveResource.setChannelId(receiveResourceAddDTO.getChannelId());
		ReceiveResource receiveResourceQuery = super.getOne(Condition.getQueryWrapper(receiveResource));
		Assert.isTrue(null == receiveResourceQuery, I18nUtil.language("payment.resource.error"));
		ChannelConfigEntity channelConfigEntity = channelConfigService.getById(receiveResourceAddDTO.getChannelId());
		BeanUtils.copyProperties(receiveResourceAddDTO, receiveResource);
		receiveResource.setId(null);
		receiveResource.setCreateTime(new Date());
		receiveResource.setStatus(ReceiveEnum.IDLE);
		receiveResource.setSymbol(channelConfigEntity.getSymbol());
		Boolean flag = super.saveOrUpdate(receiveResource);
		log.info("支付资源新增结果={},{}", JSON.toJSON(receiveResource), flag);
		return flag;
	}

	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_ACCOUNT, param = "#receiveResourceUpdateDTO.id")
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateReceiveResource(ReceiveResourceUpdateDTO receiveResourceUpdateDTO) {
		log.info("{}资源更新入参={}", receiveResourceUpdateDTO.getAccount(), JSON.toJSON(receiveResourceUpdateDTO));
		if (receiveResourceUpdateDTO.getChannelNoValue().contains(ResourceTypeEnum.BANK.getType())) {
			if (StringUtils.isEmpty(receiveResourceUpdateDTO.getBankName()) || StringUtils.isEmpty(receiveResourceUpdateDTO.getName())) {
				Assert.isTrue(false, I18nUtil.language("payment.resource.param"));
			}
		}
		ReceiveResource receiveResourceUpdate = super.getById(receiveResourceUpdateDTO.getId());
		//订单占用，不可修改
		if (!receiveResourceUpdateDTO.getAccount().equals(receiveResourceUpdate.getAccount())||receiveResourceUpdateDTO.getChannelNo().equals(receiveResourceUpdate.getChannelNo())) {
			QueryWrapper<DepositOrderEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("channel_id", receiveResourceUpdate.getChannelId());
			queryWrapper.eq("address", receiveResourceUpdate.getAccount());
			queryWrapper.eq("release_status", 1);
			List<DepositOrderEntity> depositOrderEntityQry = depositOrderService.getBaseMapper().selectList(queryWrapper);
			if (!CollectionUtils.isEmpty(depositOrderEntityQry)) {
				Assert.isTrue(false, I18nUtil.language("payment.resource.update"));
			}
		}
		ReceiveResource receiveResource = new ReceiveResource();
		String sourceAccount = receiveResourceUpdate.getAccount();
		String sourceChannelId = String.valueOf(receiveResourceUpdate.getChannelId());
		if (!sourceAccount.equals(receiveResourceUpdateDTO.getAccount()) ||
			!sourceChannelId.equals(String.valueOf(receiveResourceUpdateDTO.getChannelId()))) {
			receiveResource.setAccount(receiveResourceUpdateDTO.getAccount());
			receiveResource.setChannelId(receiveResourceUpdateDTO.getChannelId());
			ReceiveResource receiveResourceQuery = super.getOne(Condition.getQueryWrapper(receiveResource));
			Assert.isTrue(null == receiveResourceQuery, I18nUtil.language("payment.resource.error"));
		}
		BigDecimal ratio = BigDecimal.valueOf(0.9);
		BeanUtils.copyProperties(receiveResourceUpdateDTO, receiveResource);
		receiveResource.setStatus(receiveResourceUpdate.getStatus());
		//自动停用且大于0，修改时，如果总限额<=0，或者总限额有修改过，去判断一下是否限额了，如果不是，更新为空闲
		if (receiveResourceUpdate.getStatus().equals(ReceiveEnum.AUTOSTOP)) {
			ReceiveResouceDTO receiveResouceDTO = new ReceiveResouceDTO();
			receiveResouceDTO.setAddress(receiveResourceUpdate.getAccount());
			receiveResouceDTO.setChannelId(receiveResourceUpdate.getChannelId());
			BigDecimal totalOrderAmount = depositOrderService.getTotalOrderAmount(receiveResouceDTO);
			receiveResouceDTO.setStartTime(DateUtil.getCurrentDayStartTime());
			receiveResouceDTO.setEndTime(DateUtil.getCurrentDayEndTime());
			BigDecimal dayAmount = depositOrderService.getTotalOrderAmount(receiveResouceDTO);
			//修改了日限额或者总限额，重新刷新状态
			if (receiveResourceUpdate.getTotalLimitAmount().compareTo(receiveResourceUpdateDTO.getTotalLimitAmount()) != 0 ||
				receiveResourceUpdate.getDayLimitAmount().compareTo(receiveResourceUpdateDTO.getDayLimitAmount()) != 0) {
				//没达到总限额也没达到日限额则空闲
				BigDecimal totalLimitAmount = receiveResourceUpdateDTO.getTotalLimitAmount().multiply(ratio);
				BigDecimal dayLimitAmount = receiveResourceUpdateDTO.getDayLimitAmount().multiply(ratio);
				if (totalLimitAmount.compareTo(totalOrderAmount) > 0 && dayLimitAmount.compareTo(dayAmount) > 0) {
					receiveResource.setStatus(ReceiveEnum.IDLE);
				}
			}
			//总限额和日限额都修改为<0则不限额，空闲状态
			if (receiveResourceUpdateDTO.getTotalLimitAmount().compareTo(BigDecimal.ZERO) <= 0 && receiveResourceUpdateDTO.getDayLimitAmount().compareTo(BigDecimal.ZERO) <= 0) {
				receiveResource.setStatus(ReceiveEnum.IDLE);
			}
		}
		receiveResource.setUpdateTime(new Date());
		Boolean flag = super.saveOrUpdate(receiveResource);
		log.info("{}资源更新结果={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), flag);
		return flag;
	}

	@Override
	public Boolean operation(ReceiveResourceOperationDTO receiveResourceOperationDTO) {
		log.info("支付资源operation入参={}",JSON.toJSON(receiveResourceOperationDTO));
		ReceiveResource receiveResource = super.getById(receiveResourceOperationDTO.getId());
		receiveResource.setStatus(receiveResourceOperationDTO.getStatus());
		log.info("{}资源更新结果operation={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), true);
		return super.saveOrUpdate(receiveResource);
	}

	@Override
	public List<ReceiveResource> getByChannelId(Long channelId, Set<Long> ids) {
		QueryWrapper<ReceiveResource> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("channel_id", channelId).eq("status", 0);
		if (null != ids && ids.size() > 0) {
			queryWrapper.notIn("id", ids);
		}
		queryWrapper.orderByDesc("weight");
		List<ReceiveResource> receiveResourceList = this.baseMapper.selectList(queryWrapper);
		return receiveResourceList;
	}

	@Override
	public List<PaymentVO> paymentTypeList() {
		QueryWrapper<ChannelConfigEntity> queryWrapper = new QueryWrapper<>();
		List<PaymentVO> paymentVOS = new ArrayList<>();
		queryWrapper.eq("funds_type", 1);
		queryWrapper.eq("status", 1);
		queryWrapper.eq("payment_type", 1);
		List<ChannelConfigEntity> channelConfigEntityList = channelConfigService.list(queryWrapper);
		if (!CollectionUtils.isEmpty(channelConfigEntityList)) {
			channelConfigEntityList.forEach(channelConfigEntity -> {
				PaymentVO paymentVO = new PaymentVO();
				paymentVO.setChannelId(channelConfigEntity.getId());
				paymentVO.setChannelNoValue(channelConfigEntity.getChannelNoValue());
				paymentVO.setChannelNo(channelConfigEntity.getChannelNo());
				paymentVOS.add(paymentVO);
			});
		}
		return paymentVOS;
	}

	@Override
	public Boolean releaseResources(DepositOrderEntity depositOrderEntity) {
		log.info("支付资源releaseResources入参={}",JSON.toJSON(depositOrderEntity));
		QueryWrapper<ReceiveResource> receiveResourceQueryWrapper = new QueryWrapper<>();
		receiveResourceQueryWrapper.eq("channel_id", depositOrderEntity.getChannelId());
		receiveResourceQueryWrapper.eq("account", depositOrderEntity.getAddress());
		ReceiveResource receiveResource = super.getOne(receiveResourceQueryWrapper);
		receiveResource.setStatus(ReceiveEnum.IDLE);
		log.info("{}资源更新结果releaseResources={},{}", receiveResource.getAccount(), JSON.toJSON(receiveResource), true);
		return super.saveOrUpdate(receiveResource);

	}
}
