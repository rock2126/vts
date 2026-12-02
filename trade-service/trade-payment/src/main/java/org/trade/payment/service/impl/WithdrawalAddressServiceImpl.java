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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.trade.payment.dto.WithdrawalAddressModifyDTO;
import org.trade.payment.entity.WithdrawalAddressEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.WithdrawalAddressExcel;
import org.trade.payment.mapper.WithdrawalAddressMapper;
import org.trade.payment.service.IWithdrawalAddressService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 用户出金地址管理表 服务实现类
 *
 * @since 2024-12-11
 */
@Service
public class WithdrawalAddressServiceImpl extends ServiceImpl<WithdrawalAddressMapper, WithdrawalAddressEntity> implements IWithdrawalAddressService {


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
	public Boolean modifyWithdrawalAddress(WithdrawalAddressModifyDTO request) {
		return baseMapper.updateOwnedRemark(request.getId(), AuthUtil.getUserId(), request.getRemark()) == 1;
	}

	@Override
	public Boolean deleteLogic(Long id) {
		return baseMapper.deleteOwned(id, AuthUtil.getUserId()) == 1;
	}
}
