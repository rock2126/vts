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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.payment.common.ShareDataService;
import org.trade.payment.constant.MockConstant;
import org.trade.payment.constant.PaymentLockConstant;
import org.trade.payment.dto.*;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.ChannelLanguageEntity;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.entity.WithdrawalOrderEntity;
import org.trade.payment.enums.ChanelPaymentTypeEnum;
import org.trade.payment.excel.ChannelConfigExcel;
import org.trade.payment.mapper.ChannelConfigMapper;
import org.trade.payment.mapper.ChannelLanguageMapper;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.service.IExchangeRateService;
import org.trade.payment.vo.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 渠道管理配置表 服务实现类
 *
 * @author sam
 * @since 2024-12-10
 */
@Service
@Slf4j
public class ChannelConfigServiceImpl extends ServiceImpl<ChannelConfigMapper, ChannelConfigEntity> implements IChannelConfigService {

	@Resource
	private IExchangeRateService exchangeRateService;

	@Resource
	private ShareDataService shareDataService;

	@Autowired
	private ChannelLanguageMapper channelLanguageMapper;


	@Override
	public IPage<ChannelConfigPageVO> selectChannelConfigPage(IPage<ChannelConfigPageVO> page, ChannelConfigSearchDTO channelConfig) {
		return page.setRecords(baseMapper.selectChannelConfigPage(page, channelConfig));
	}


	@Override
	public List<ChannelConfigExcel> exportChannelConfig(Wrapper<ChannelConfigEntity> queryWrapper) {
		List<ChannelConfigExcel> channelConfigList = baseMapper.exportChannelConfig(queryWrapper);
		return channelConfigList;
	}

	@Override
	public List<PaymentTypeVO> paymentTypeList(Integer fundsType) {
		QueryWrapper<ChannelConfigEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 1);
		queryWrapper.eq("is_deleted", 0);
		queryWrapper.eq("funds_type", fundsType);
		List<ChannelConfigEntity> channelConfigEntityList = baseMapper.selectList(queryWrapper);
		List<PaymentTypeVO> paymentTypeVOList = new ArrayList<>(10);
		if (!CollectionUtils.isEmpty(channelConfigEntityList)) {
			channelConfigEntityList.forEach(channelConfigEntity -> {
				PaymentTypeVO paymentTypeVO = new PaymentTypeVO();
				BeanUtils.copyProperties(channelConfigEntity, paymentTypeVO);
				ExchangeRateEntity exchangeRateEntity = exchangeRateService.getById(channelConfigEntity.getExchangeRateId());
				paymentTypeVO.setExchangeRatio(exchangeRateEntity.getExchangeRatio());
				paymentTypeVO.setBaseCurrency(exchangeRateEntity.getBaseCurrency());
				paymentTypeVOList.add(paymentTypeVO);
			});
		}
		return paymentTypeVOList;
	}


	@Override
	public List<PaymentTypeVO> withdrawalTypeList() {
		QueryWrapper<ChannelConfigEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("status", 1);
		queryWrapper.eq("fund_type", 1);
		queryWrapper.eq("is_deleted", 0);
		List<ChannelConfigEntity> channelConfigEntityList = baseMapper.selectList(queryWrapper);
		List<PaymentTypeVO> paymentTypeVOList = new ArrayList<>(10);
		if (!CollectionUtils.isEmpty(channelConfigEntityList)) {
			channelConfigEntityList.forEach(channelConfigEntity -> {
				PaymentTypeVO paymentTypeVO = new PaymentTypeVO();
				paymentTypeVO.setSymbol(channelConfigEntity.getSymbol());
				paymentTypeVO.setChannelId(channelConfigEntity.getId());
				paymentTypeVOList.add(paymentTypeVO);
			});
		}
		return paymentTypeVOList;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = PaymentLockConstant.CREATE_CHANNEL, param = "#channelConfigAddDTO.userId")
	public Boolean saveChannelConfig(ChannelConfigAddDTO channelConfigAddDTO) {
		log.info("新增渠道入参={}", JSON.toJSON(channelConfigAddDTO));
		ExchangeRateEntity exchangeRateEntity = exchangeRateService.getById(channelConfigAddDTO.getExchangeRateId());
		ChannelConfigEntity channelConfigEntity = new ChannelConfigEntity();
		BeanUtils.copyProperties(channelConfigAddDTO, channelConfigEntity);
		//特殊转义，wechat/alipay/bank转义成OTC类型，其它为链上支付类型
		channelConfigEntity.setPaymentType(convertPaymentType(channelConfigAddDTO.getChannelNoValue()));
		channelConfigEntity.setCreateTime(new Date());
		channelConfigEntity.setBaseCurrency(exchangeRateEntity.getBaseCurrency());
		channelConfigEntity.setExchangeRateId(channelConfigAddDTO.getExchangeRateId());
		channelConfigEntity.setSymbol(exchangeRateEntity.getCurrencyCode());
		//从内存取字典对应的name值
		String channelName = shareDataService.getDataByKey(channelConfigAddDTO.getChannelType());
		String channelNo = shareDataService.getDataByKey(channelConfigAddDTO.getChannelNoValue());
		channelConfigEntity.setChannelName(channelName);
		channelConfigEntity.setChannelNo(channelNo);
		super.saveOrUpdate(channelConfigEntity);
		//保存多语言
		if (!CollectionUtils.isEmpty(channelConfigAddDTO.getChannelLanguageAddDTOList())) {
			channelConfigAddDTO.getChannelLanguageAddDTOList().forEach(channelLanguageAddDTO -> {
				ChannelLanguageEntity channelLanguageEntity = new ChannelLanguageEntity();
				BeanUtils.copyProperties(channelLanguageAddDTO, channelLanguageEntity);
				channelLanguageEntity.setCreateTime(new Date());
				channelLanguageEntity.setChannelId(channelConfigEntity.getId());
				channelLanguageMapper.insert(channelLanguageEntity);
			});
		}
		log.info("新增渠道结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	/**
	 * 字典值转换成支付类型
	 *
	 * @param channelNoValue
	 */
	private ChanelPaymentTypeEnum convertPaymentType(String channelNoValue) {
		if (channelNoValue.contains("wechat") || channelNoValue.contains("WECHAT") || channelNoValue.contains("alipay") ||
			channelNoValue.contains("ALIPAY") || channelNoValue.contains("bank") || channelNoValue.contains("BANK")) {
			return ChanelPaymentTypeEnum.OTC;
		}
		return ChanelPaymentTypeEnum.CHAIN;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateChannelConfig(ChannelConfigUpdateDTO channelConfigUpdateDTO) {
		log.info("更新渠道入参={}", JSON.toJSON(channelConfigUpdateDTO));
		ChannelConfigEntity channelConfigEntity = this.baseMapper.selectById(channelConfigUpdateDTO.getId());
		BeanUtils.copyProperties(channelConfigUpdateDTO, channelConfigEntity);
		//变更了入金币种，RONG余的字段更新
		ExchangeRateEntity exchangeRateEntity = exchangeRateService.getById(channelConfigUpdateDTO.getExchangeRateId());
		channelConfigEntity.setSymbol(exchangeRateEntity.getCurrencyCode());
		channelConfigEntity.setBaseCurrency(exchangeRateEntity.getBaseCurrency());
		super.saveOrUpdate(channelConfigEntity);
		//删除多语言
		QueryWrapper<ChannelLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("channel_id", channelConfigUpdateDTO.getId());
		channelLanguageMapper.delete(queryWrapper);
		//保存多语言
		if (!CollectionUtils.isEmpty(channelConfigUpdateDTO.getChannelLanguageAddDTOList())) {
			channelConfigUpdateDTO.getChannelLanguageAddDTOList().forEach(channelLanguageAddDTO -> {
				ChannelLanguageEntity channelLanguageEntity = new ChannelLanguageEntity();
				BeanUtils.copyProperties(channelLanguageAddDTO, channelLanguageEntity);
				channelLanguageEntity.setCreateTime(new Date());
				channelLanguageEntity.setChannelId(channelConfigUpdateDTO.getId());
				channelLanguageMapper.insert(channelLanguageEntity);
			});
		}
		log.info("更新渠道结果={}", Boolean.TRUE);
		return Boolean.TRUE;
	}

	@Override
	public IPage<PaymentMethodVO> fundsMethodPageList(IPage<PaymentMethodVO> page, PaymentMethodDTO paymentMethodDTO) {
		IPage<PaymentMethodVO> iPage = baseMapper.fundsMethodPageList(page, paymentMethodDTO);
		List<PaymentMethodVO> paymentMethodVOList = iPage.getRecords();
		if (!CollectionUtils.isEmpty(paymentMethodVOList)) {
			paymentMethodVOList.forEach(paymentMethodVO -> {
				//目前渠道数据不多，后续数据多这里需要优化一下
				if (!paymentMethodVO.getChannelNo().equals(MockConstant.EXKEY)) {
					try {
						paymentMethodVO.setChannelId(paymentMethodVO.getId());
						QueryWrapper<ChannelLanguageEntity> queryWrapper = new QueryWrapper<>();
						queryWrapper.eq("channel_id", paymentMethodVO.getChannelId());
						queryWrapper.eq("language", paymentMethodDTO.getLanguage().getCode());
						ChannelLanguageEntity channelConfigEntity = channelLanguageMapper.selectOne(queryWrapper);
						paymentMethodVO.setExplanation(channelConfigEntity.getExplanation());
						paymentMethodVO.setNotice(channelConfigEntity.getNotice());
					} catch (Exception e) {

					}
				}
			});
		}
		return iPage;
	}

	@Override
	public Boolean updateStatus(ChannelStatusUpdateDTO channelStatusUpdateDTO) {
		log.info("渠道updateStatus入参={}", channelStatusUpdateDTO);
		ChannelConfigEntity channelConfigEntity = new ChannelConfigEntity();
		BeanUtils.copyProperties(channelStatusUpdateDTO, channelConfigEntity);
		return super.updateById(channelConfigEntity);
	}

}
