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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.stereotype.Service;
import org.trade.payment.dto.WithdrawalBankModifyDTO;
import org.trade.payment.entity.WithdrawalBankEntity;
import org.trade.payment.mapper.WithdrawalBankMapper;
import org.trade.payment.service.IWithdrawalBankService;
import org.trade.payment.vo.WithdrawalBankPageVO;


/**
 * 用户出金地址管理表 服务实现类
 *
 * @since 2024-12-11
 */
@Service
public class WithdrawalBankServiceImpl extends ServiceImpl<WithdrawalBankMapper, WithdrawalBankEntity> implements IWithdrawalBankService {


	@Override
	public IPage<WithdrawalBankPageVO> selectWithdrawalBankPage(IPage<WithdrawalBankPageVO> page) {
		Long userId = AuthUtil.getUserId();
		return page.setRecords(baseMapper.selectWithdrawalBankPage(page, userId));
	}

	@Override
	public Boolean modifyWithdrawalBank(WithdrawalBankModifyDTO request) {
		return baseMapper.updateOwnedRemark(request.getId(), AuthUtil.getUserId(), request.getRemark()) == 1;
	}

	@Override
	public Boolean deleteLogic(Long id) {
		return baseMapper.deleteOwned(id, AuthUtil.getUserId()) == 1;
	}
}
