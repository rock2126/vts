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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cregis.core.client.CregisClient;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.payment.dto.DepositOrderClientQueryDTO;
import org.trade.payment.dto.WithdrawalAddressModifyDTO;
import org.trade.payment.dto.WithdrawalBankModifyDTO;
import org.trade.payment.dto.WithdrawalOrderAddDTO;
import org.trade.payment.entity.WithdrawalAddressEntity;
import org.trade.payment.entity.WithdrawalBankEntity;
import org.trade.payment.excel.WithdrawalAddressExcel;
import org.trade.payment.mapper.WithdrawalAddressMapper;
import org.trade.payment.mapper.WithdrawalBankMapper;
import org.trade.payment.service.IWithdrawalAddressService;
import org.trade.payment.service.IWithdrawalBankService;
import org.trade.payment.vo.DepositOrderClientPageVO;
import org.trade.payment.vo.WithdrawalAddressDelVO;
import org.trade.payment.vo.WithdrawalAddressPageVO;
import org.trade.payment.vo.WithdrawalBankPageVO;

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
public class WithdrawalBankServiceImpl extends ServiceImpl<WithdrawalBankMapper, WithdrawalBankEntity> implements IWithdrawalBankService {


	@Override
	public IPage<WithdrawalBankPageVO> selectWithdrawalBankPage(IPage<WithdrawalBankPageVO> page) {
		Long userId = AuthUtil.getUserId();
		return page.setRecords(baseMapper.selectWithdrawalBankPage(page, userId));
	}

	@Override
	public Boolean modifyWithdrawalBank(WithdrawalBankModifyDTO withdrawalBankModifyDTO) {
		log.info("出金银行卡修改入参={}", JSON.toJSON(withdrawalBankModifyDTO));
		WithdrawalBankEntity withdrawalBankEntity = new WithdrawalBankEntity();
		BeanUtils.copyProperties(withdrawalBankModifyDTO, withdrawalBankEntity);
		return super.updateById(withdrawalBankEntity);
	}


	@Override
	public Boolean deleteLogic(Long id) {
		log.info("删除银行卡入参={}", id);
		WithdrawalBankEntity withdrawalBankEntity = super.getOne(new LambdaQueryWrapper<WithdrawalBankEntity>().eq(WithdrawalBankEntity::getId, id));
		withdrawalBankEntity.setIsDeleted(true);
		return super.updateById(withdrawalBankEntity);
	}



}
