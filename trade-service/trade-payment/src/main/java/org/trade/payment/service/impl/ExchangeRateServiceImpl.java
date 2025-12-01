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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.payment.dto.ExchangeRateAddDTO;
import org.trade.payment.dto.ExchangeRateUpdateDTO;
import org.trade.payment.entity.ExchangeRateEntity;
import org.trade.payment.entity.ExchangeRateLogEntity;
import org.trade.payment.service.IExchangeRateLogService;
import org.trade.payment.vo.ExchangeRateVO;
import org.trade.payment.excel.ExchangeRateExcel;
import org.trade.payment.mapper.ExchangeRateMapper;
import org.trade.payment.service.IExchangeRateService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 汇率管理表 服务实现类
 *
 * @author sam
 * @since 2024-12-12
 */
@Service
@Slf4j
public class ExchangeRateServiceImpl extends ServiceImpl<ExchangeRateMapper, ExchangeRateEntity> implements IExchangeRateService {

	@Resource
	private IExchangeRateLogService exchangeRateLogService;

	@Override
	public IPage<ExchangeRateVO> selectExchangeRatePage(IPage<ExchangeRateVO> page, ExchangeRateVO exchangeRate) {
		return page.setRecords(baseMapper.selectExchangeRatePage(page, exchangeRate));
	}


	@Override
	public List<ExchangeRateExcel> exportExchangeRate(Wrapper<ExchangeRateEntity> queryWrapper) {
		List<ExchangeRateExcel> exchangeRateList = baseMapper.exportExchangeRate(queryWrapper);
		//exchangeRateList.forEach(exchangeRate -> {
		//	exchangeRate.setTypeName(DictCache.getValue(DictEnum.YES_NO, ExchangeRate.getType()));
		//});
		return exchangeRateList;
	}

	@Override
	public Boolean saveExchangeRate(ExchangeRateAddDTO exchangeRateAddDTO) {
		log.info("汇率新增入参={}", JSON.toJSON(exchangeRateAddDTO));
		ExchangeRateEntity exchangeRateEntity = new ExchangeRateEntity();
		BeanUtils.copyProperties(exchangeRateAddDTO, exchangeRateEntity);
		exchangeRateEntity.setCreateTime(new Date());
		Boolean flag = super.saveOrUpdate(exchangeRateEntity);
		log.info("汇率新增结果={},{}", JSON.toJSON(exchangeRateEntity), flag);
		return flag;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Boolean updateExchangeRate(ExchangeRateUpdateDTO exchangeRateUpdateDTO) {
		log.info("汇率更新入参={}", JSON.toJSON(exchangeRateUpdateDTO));
		ExchangeRateEntity exchangeRateEntity = super.getById(exchangeRateUpdateDTO.getId());
		exchangeRateEntity.setExchangeRatio(exchangeRateUpdateDTO.getExchangeRatio());
		exchangeRateEntity.setUpdateTime(new Date());
		super.saveOrUpdate(exchangeRateEntity);
		ExchangeRateLogEntity exchangeRateLogEntity = new ExchangeRateLogEntity();
		BeanUtils.copyProperties(exchangeRateEntity, exchangeRateLogEntity);
		exchangeRateLogEntity.setExchangeRateId(exchangeRateUpdateDTO.getId());
		exchangeRateLogEntity.setId(null);
		exchangeRateLogEntity.setModifier(AuthUtil.getUserAccount());
		exchangeRateLogService.saveOrUpdate(exchangeRateLogEntity);
		Boolean flag = super.saveOrUpdate(exchangeRateEntity);
		log.info("汇率更新结果={}", JSON.toJSON(exchangeRateUpdateDTO), flag);
		return flag;
	}

	@Override
	public Boolean deleteLogic(Long id) {
		ExchangeRateEntity exchangeRateEntity = super.getOne(new LambdaQueryWrapper<ExchangeRateEntity>().eq(ExchangeRateEntity::getId, id));
		log.info("汇率删除入参={},{}", id,JSON.toJSON(exchangeRateEntity));
		Assert.isTrue(null != exchangeRateEntity, I18nUtil.language("return.delete_fail"));
		exchangeRateEntity.setIsDeleted(true);
		return super.updateById(exchangeRateEntity);
	}

	@Override
	public List<ExchangeRateVO> symbolTypeList() {
		QueryWrapper<ExchangeRateEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_deleted", 0);
		List<ExchangeRateEntity> exchangeRateEntityList = baseMapper.selectList(queryWrapper);
		List<ExchangeRateVO> exchangeRateVOList = new ArrayList<>(10);
		if (!CollectionUtils.isEmpty(exchangeRateEntityList)) {
			exchangeRateEntityList.forEach(exchangeRateEntity -> {
				ExchangeRateVO exchangeRateVO = new ExchangeRateVO();
				BeanUtils.copyProperties(exchangeRateEntity, exchangeRateVO);
				exchangeRateVOList.add(exchangeRateVO);
			});
		}
		return exchangeRateVOList;
	}

}
