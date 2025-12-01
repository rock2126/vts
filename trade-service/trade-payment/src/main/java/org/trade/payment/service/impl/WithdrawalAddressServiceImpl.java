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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cregis.core.client.CregisClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.trade.core.entity.AccountEntity;
import org.trade.payment.dto.DepositOrderClientQueryDTO;
import org.trade.payment.dto.WithdrawalAddressModifyDTO;
import org.trade.payment.dto.WithdrawalOrderAddDTO;
import org.trade.payment.entity.WithdrawalAddressEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.WithdrawalAddressExcel;
import org.trade.payment.mapper.WithdrawalAddressMapper;
import org.trade.payment.service.IWithdrawalAddressService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.Date;
import java.util.List;

/**
 * 用户出金地址管理表 服务实现类
 *
 * @author sam
 * @since 2024-12-11
 */
@Service
@Slf4j
public class WithdrawalAddressServiceImpl extends ServiceImpl<WithdrawalAddressMapper, WithdrawalAddressEntity> implements IWithdrawalAddressService {

	@Autowired
	private CregisClient cregisClient;

	@Override
	public IPage<WithdrawalAddressPageVO> selectWithdrawalAddressPage(IPage<WithdrawalAddressPageVO> page) {
		Long userId=AuthUtil.getUserId();
		return page.setRecords(baseMapper.selectWithdrawalAddressPage(page, userId));
	}


	@Override
	public List<WithdrawalAddressExcel> exportWithdrawalAddress(Wrapper<WithdrawalAddressEntity> queryWrapper) {
		List<WithdrawalAddressExcel> withdrawalAddressList = baseMapper.exportWithdrawalAddress(queryWrapper);
		return withdrawalAddressList;
	}

	@Override
	public Boolean createWithdrawalOrder(WithdrawalOrderAddDTO withdrawalOrderAddDTO) {
		//生成提币订单，调资金服务扣减资金
		WithdrawalAddressEntity withdrawalAddressEntity = new WithdrawalAddressEntity();
		BeanUtils.copyProperties(withdrawalOrderAddDTO, withdrawalAddressEntity);
		withdrawalAddressEntity.setCreateTime(new Date());
		baseMapper.insert(withdrawalAddressEntity);
		return true;
	}

	@Override
	public IPage<DepositOrderClientPageVO> selectDepositOrderPage(IPage<Object> page, DepositOrderClientQueryDTO depositOrderClientQueryDTO) {
		return null;
	}

	@Override
	public Boolean modifyWithdrawalAddress(WithdrawalAddressModifyDTO withdrawalAddressModifyDTO) {
		log.info("出金地址修改={}", JSON.toJSON(withdrawalAddressModifyDTO));
		WithdrawalAddressEntity addressEntity = super.getById(withdrawalAddressModifyDTO.getId());
		if(!addressEntity.getUserId().equals(AuthUtil.getUserId())){
			throw new IllegalArgumentException("帳號異常");
		}
		addressEntity.setRemark(withdrawalAddressModifyDTO.getRemark());
		return super.updateById(addressEntity);
	}

	@Override
	public Boolean delWithdrawalAddress(WithdrawalAddressDelVO withdrawalAddressDelVO) {
		return true;
	}

	@Override
	public Boolean deleteLogic(Long id) {
		log.info("出金deleteLogic={}",id);
		WithdrawalAddressEntity withdrawalAddressEntity = super.getOne(new LambdaQueryWrapper<WithdrawalAddressEntity>().eq(WithdrawalAddressEntity::getId, id));
		withdrawalAddressEntity.setIsDeleted(true);
		return super.updateById(withdrawalAddressEntity);
	}



	@Override
	public IPage<WithdrawalBankPageVO> selectWithdrawalBankPage(IPage<WithdrawalBankPageVO> page) {
		return null;
	}

}
