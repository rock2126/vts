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
package org.trade.crm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.mapper.BankCardMapper;
import org.trade.crm.service.IBankCardService;
import org.trade.crm.service.IClientService;
import org.trade.crm.vo.BankCardVO;
import org.trade.crm.vo.ExamineVO;

import java.util.Date;

/**
 * 银行卡 服务实现类
 *
 * @author trade
 * @since 2024-05-11
 */
@Service
public class BankCardServiceImpl extends ServiceImpl<BankCardMapper, BankCardEntity> implements IBankCardService {

	@Autowired
	private IClientService clientService;

	@Override
	public Boolean examine(ExamineVO examineVO) {
		BankCardEntity bankCard = super.getById(examineVO.getId());
		Assert.notNull(bankCard, I18nUtil.language("validate.not_null", "bankCard"));
		Assert.isTrue(bankCard.getStatus() == ExamineStatus.TODO, I18nUtil.language("crm.examine_fail"));
		bankCard.setAuditUserId(AuthUtil.getUserId());
		bankCard.setAuditTime(new Date());
		bankCard.setStatus(examineVO.getStatus());
		bankCard.setRemark(examineVO.getRemark());
		Assert.isTrue(super.saveOrUpdate(bankCard), I18nUtil.language("return.save_fail"));

		if (examineVO.getStatus() == ExamineStatus.SUCCESS) {
			// 修改客户信息
			ClientEntity clientEntity = clientService.getById(bankCard.getClientId());
			clientEntity.setIsBankcardBind(true);
			return clientService.saveOrUpdate(clientEntity);
		}
		return true;
	}

	@Override
	public IPage<BankCardVO> selectBankCardPage(IPage<BankCardVO> page, BankCardVO bankCard) {
		return page.setRecords(baseMapper.selectBankCardPage(page, bankCard));
	}

}
