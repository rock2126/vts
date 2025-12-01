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
package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.dto.DepositOrderClientQueryDTO;
import org.trade.payment.dto.WithdrawalAddressModifyDTO;
import org.trade.payment.dto.WithdrawalOrderAddDTO;
import org.trade.payment.entity.WithdrawalAddressEntity;
import org.trade.payment.vo.*;
import org.trade.payment.excel.WithdrawalAddressExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 用户出金地址管理表 服务类
 *
 * @author sam
 * @since 2024-12-11
 */
public interface IWithdrawalAddressService extends IService<WithdrawalAddressEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	IPage<WithdrawalAddressPageVO> selectWithdrawalAddressPage(IPage<WithdrawalAddressPageVO> page);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<WithdrawalAddressExcel> exportWithdrawalAddress(Wrapper<WithdrawalAddressEntity> queryWrapper);


	Boolean createWithdrawalOrder(WithdrawalOrderAddDTO withdrawalOrderAddDTO);

	IPage<DepositOrderClientPageVO> selectDepositOrderPage(IPage<Object> page, DepositOrderClientQueryDTO depositOrderClientQueryDTO);

	Boolean modifyWithdrawalAddress(WithdrawalAddressModifyDTO withdrawalAddressModifyDTO);

	Boolean delWithdrawalAddress(WithdrawalAddressDelVO withdrawalAddressDelVO);

	Boolean deleteLogic(Long id);

	IPage<WithdrawalBankPageVO> selectWithdrawalBankPage(IPage<WithdrawalBankPageVO> page);
}
