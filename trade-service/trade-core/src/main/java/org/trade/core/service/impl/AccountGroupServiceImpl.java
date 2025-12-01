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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.mapper.AccountGroupMapper;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.vo.AccountGroupVO;
import org.trade.core.vo.save.AccountGroupCloneVO;

import java.util.List;

/**
 * 交易账户组 服务实现类
 *
 * @author trade
 * @since 2024-04-25
 */
@Slf4j
@Service
public class AccountGroupServiceImpl extends ServiceImpl<AccountGroupMapper, AccountGroupEntity> implements IAccountGroupService {

	@Autowired
	private ICacheService cacheService;
	@Autowired
	private ISymbolConfService symbolConfService;
	@Autowired
	private IAccountGroupSymbolsService accountGroupSymbolsService;

	/**
	 * 获取账户组信息
	 * @param accountGroupId
	 * @return
	 */
	@Override
	public AccountGroupEntity getAccountGroup(Long accountGroupId) {
		String accountGroupStr = cacheService.cacheAccountGroup(accountGroupId);
		AccountGroupEntity accountGroup = JSON.parseObject(accountGroupStr, AccountGroupEntity.class);
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
		return accountGroup;
	}

	/**
	 * 获取账户交易品种信息
	 * @param accountGroupId
	 * @param symbol
	 * @return
	 */
	@Override
	public SymbolConfEntity getSymbolConf(Long accountGroupId, String symbol) {
		String accountGroupSymbolConf = cacheService.cacheAccountGroupSymbolConf(accountGroupId, symbol);
		SymbolConfEntity symbolConf = JSON.parseObject(accountGroupSymbolConf, SymbolConfEntity.class);
		Assert.notNull(symbolConf, I18nUtil.language("validate.not_null", "symbolConf"));
		return symbolConf;
	}

	@Override
	public IPage<AccountGroupVO> selectAccountGroupPage(IPage<AccountGroupVO> page, AccountGroupVO accountGroup) {
		return page.setRecords(baseMapper.selectAccountGroupPage(page, accountGroup));
	}

	@Override
	@Transactional
	public Boolean deleteGroupAndConf(Long id) {
		AccountGroupEntity accountGroup = super.getById(id);
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));

		// 验证账户组是否存在账号和交易订单
		Integer validate = baseMapper.deleteAccountGroupValidate(id);
		Assert.isTrue(validate == 0, I18nUtil.language("core.cannot_delete_account_group"));

		// 删除账户组品种和配置
		QueryWrapper<AccountGroupSymbolsEntity> agsQueryWrapper = new QueryWrapper<>();
		agsQueryWrapper.eq("account_group_id", id);
		List<AccountGroupSymbolsEntity> agsList = accountGroupSymbolsService.list(agsQueryWrapper);
		for (AccountGroupSymbolsEntity accountGroupSymbols : agsList) {
			// 删除配置
			if (accountGroupSymbols.getSymbolConfId() != null) {
				boolean removeConf = symbolConfService.removeById(accountGroupSymbols.getSymbolConfId());
				log.info("【删除配置】 {}, {}", accountGroupSymbols.getSymbolConfId(), removeConf);
				Assert.isTrue(removeConf, I18nUtil.language("return.delete_fail"));
			}
			// 删除关联品种
			boolean removeAgs = accountGroupSymbolsService.removeById(accountGroupSymbols.getId());
			log.info("【删除关联品种】 {}, {}", accountGroupSymbols.getId(), removeAgs);
			Assert.isTrue(removeAgs, I18nUtil.language("return.delete_fail"));
		}

		// 删除账户组
		boolean removeAg = super.removeById(id);
		log.info("【删除账户组】 {}, {}", id, removeAg);
		Assert.isTrue(removeAg, I18nUtil.language("return.delete_fail"));
		return removeAg;
	}

	/**
	 * 交易账户组克隆
	 * @param accountGroupClone
	 * @return
	 */
	@Override
	@Transactional
	public Boolean accountGroupClone(AccountGroupCloneVO accountGroupClone) {
		// 查询克隆交易账户组信息
		AccountGroupEntity accountGroup = super.getById(accountGroupClone.getId());
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
		AccountGroupEntity accountGroupNew = new AccountGroupEntity();
		BeanUtils.copyProperties(accountGroup, accountGroupNew);
		accountGroupNew.setId(null);
		accountGroupNew.setGroupCode(accountGroupClone.getGroupCode());
		accountGroupNew.setGroupName(accountGroupClone.getGroupName());
		accountGroupNew.setIsSimulate(accountGroupClone.getIsSimulate());
		accountGroupNew.setRemark(accountGroupClone.getRemark());
		boolean accountGroupSave = super.save(accountGroupNew);
		Assert.isTrue(accountGroupSave, I18nUtil.language("return.save_fail"));

		// 查询克隆交易账户组配置信息
		QueryWrapper<AccountGroupSymbolsEntity> agsQuery = new QueryWrapper<>();
		agsQuery.eq("account_group_id", accountGroupClone.getId());
		agsQuery.eq("status", 1);
		agsQuery.eq("is_deleted", 0);
		List<AccountGroupSymbolsEntity> agsList = accountGroupSymbolsService.list(agsQuery);
		if (agsList != null) {
			for (AccountGroupSymbolsEntity accountGroupSymbols : agsList) {
				// 保存克隆配置信息
				Long symbolConfId = null;
				if (accountGroupSymbols.getSymbolConfId() != null) {
					SymbolConfEntity symbolConf = symbolConfService.getById(accountGroupSymbols.getSymbolConfId());
					Assert.notNull(symbolConf, I18nUtil.language("validate.not_null", "symbolConf"));
					SymbolConfEntity symbolConfNew = new SymbolConfEntity();
					BeanUtils.copyProperties(symbolConf, symbolConfNew);
					symbolConfNew.setId(null);
					boolean symbolConfSave = symbolConfService.save(symbolConfNew);
					Assert.isTrue(symbolConfSave, I18nUtil.language("return.save_fail"));
					symbolConfId = symbolConfNew.getId();
				}

				// 保存克隆交易品种信息
				AccountGroupSymbolsEntity accountGroupSymbolsNew = new AccountGroupSymbolsEntity();
				BeanUtils.copyProperties(accountGroupSymbols, accountGroupSymbolsNew);
				accountGroupSymbolsNew.setId(null);
				accountGroupSymbolsNew.setSymbolConfId(symbolConfId);
				accountGroupSymbolsNew.setAccountGroupId(accountGroupNew.getId());
				boolean accountGroupSymbolsSave = accountGroupSymbolsService.save(accountGroupSymbolsNew);
				Assert.isTrue(accountGroupSymbolsSave, I18nUtil.language("return.save_fail"));
			}
		}

		return true;
	}

}
