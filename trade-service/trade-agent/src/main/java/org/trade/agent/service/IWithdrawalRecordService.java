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
package org.trade.agent.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.agent.dto.WithdrawalRecordAuditDTO;
import org.trade.agent.dto.WithdrawalRecordDTO;
import org.trade.agent.dto.WithdrawalRequestDTO;
import org.trade.agent.entity.WithdrawalRecordEntity;
import org.trade.agent.vo.*;
import org.trade.agent.excel.WithdrawalRecordExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import java.util.List;

/**
 * 提现记录表 服务类
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface IWithdrawalRecordService extends IService<WithdrawalRecordEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param withdrawalRecordDTO
	 * @return
	 */
	IPage<WithdrawalRecordVO> selectWithdrawalRecordPage(IPage<WithdrawalRecordVO> page, WithdrawalRecordDTO withdrawalRecordDTO);


	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<WithdrawalRecordExcel> exportWithdrawalRecord(Wrapper<WithdrawalRecordEntity> queryWrapper);

	IPage<WithdrawalRecordVO> withdrawalRecordList(IPage<WithdrawalRecordEntity> page, WithdrawalRecordDTO withdrawalRecordDTO);

	WithdrawalRecordCountVO withdrawalRecordCount(WithdrawalRecordDTO withdrawalRecordDTO);

	Boolean refuseOrPass(WithdrawalRecordAuditDTO withdrawalRecordAuditDTO);

	UsersVO queryMoney();

	Boolean submitWithdrawal(WithdrawalRequestDTO withdrawalRequestDTO);

	List<AccountListVO> tradeAccountList();
}
