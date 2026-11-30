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
package org.trade.core.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.mapper.AccountGroupSymbolsMapper;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.vo.AccountGroupSymbolsVO;
import org.trade.core.vo.save.AccountGroupSymbolConfSaveVO;


/**
 * 交易账户组关联产品 服务实现类
 *
 * @author trade
 * @since 2024-04-25
 */
@Slf4j
@Service
public class AccountGroupSymbolsServiceImpl extends ServiceImpl<AccountGroupSymbolsMapper, AccountGroupSymbolsEntity> implements IAccountGroupSymbolsService {

	@Autowired
	private ISymbolConfService symbolConfService;
	@Autowired
	private org.trade.core.service.cache.SymbolConfigRefreshService symbolConfigRefreshService;

	@Transactional
	@Override
	public Boolean confEdit(AccountGroupSymbolConfSaveVO accountGroupSymbolConfSave) {
		// 保存配置信息
		SymbolConfEntity symbolConf = null;
		if (accountGroupSymbolConfSave.getId() != null)
			symbolConf = symbolConfService.getById(accountGroupSymbolConfSave.getId());
		else
			symbolConf = new SymbolConfEntity();

		Assert.notNull(symbolConf, I18nUtil.language("validate.not_null", "symbolConf"));
		BeanUtils.copyProperties(accountGroupSymbolConfSave, symbolConf);
		Assert.isTrue(symbolConfService.saveOrUpdate(symbolConf), I18nUtil.language("return.save_fail"));

		// 更新交易账户组关联产品配置ID
		AccountGroupSymbolsEntity accountGroupSymbols = super.getById(accountGroupSymbolConfSave.getAccountGroupSymbolsId());
		Assert.notNull(accountGroupSymbols, I18nUtil.language("validate.not_null", "accountGroupSymbols"));
		accountGroupSymbols.setSymbolConfId(symbolConf.getId());
		return super.updateById(accountGroupSymbols);
	}

	/**
	 * 清理并更新交易品种点差
	 */
	@Override
	public void clearOrUpdateRedisSymbolConf() {
		updateRedisSymbolConf();
		log.info("清理并更新交易品种点差完成！");
	}

	/**
	 * 更新交易品种配置
	 */
	@Override
	public void updateRedisSymbolConf() {
		symbolConfigRefreshService.refresh();
	}

	@Override
	public IPage<AccountGroupSymbolsVO> selectAccountGroupSymbolsPage(IPage<AccountGroupSymbolsVO> page, AccountGroupSymbolsVO accountGroupSymbols) {
		return page.setRecords(baseMapper.selectAccountGroupSymbolsPage(page, accountGroupSymbols));
	}

}
