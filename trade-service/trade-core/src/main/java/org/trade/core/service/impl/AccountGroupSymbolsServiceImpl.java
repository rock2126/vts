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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.mapper.AccountGroupSymbolsMapper;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.vo.AccountGroupSymbolsVO;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.AccountGroupSymbolConfSaveVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
	private BladeRedis bladeRedis;
	@Autowired
	private ISymbolConfService symbolConfService;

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
		bladeRedis.del(RedisKey.MARKET_SYMBOL_CONF);
		bladeRedis.del(RedisKey.TRADE_GROUP_SYMBOL_CONF);
		updateRedisSymbolConf();
		log.info("清理并更新交易品种点差完成！");
	}

	/**
	 * 更新交易品种配置
	 */
	@Override
	public void updateRedisSymbolConf() {
		Map<String, List<Long>> symbolGroupList = new HashMap<>();
		Map<String, JSONObject> symbolConfInfo = new HashMap<>();

		IAccountService accountService = SpringUtil.getBean(IAccountService.class);
		List<SymbolsPageVO> symbolsPageList = accountService.accountTradeSymbolList(null, null, null, null);
		for (SymbolsPageVO symbol : symbolsPageList) {
			// 交易品种信息
			JSONObject symbolConf = new JSONObject();
			symbolConf.put("id", symbol.getId());
			symbolConf.put("alias", symbol.getAlias());
			symbolConf.put("symbolDecimal", new BigDecimal("0.1").pow(symbol.getSymbolDecimal()));
			symbolConf.put("tradeTimeConf", symbol.getSymbolConf().getTradeTimeConf());
			symbolConf.put("quotationDelay", symbol.getSymbolConf().getQuotationDelay());
			symbolConf.put("quotationConf", symbol.getSymbolConf().getQuotationConf());
			symbolConfInfo.put(symbol.getSymbol(), symbolConf);

			// 交易品种组
			List<Long> symbolGroups = symbolGroupList.containsKey(symbol.getSymbol()) ? symbolGroupList.get(symbol.getSymbol()) : new ArrayList<>();
			symbolGroups.add(symbol.getAccountGroupId());
			symbolGroupList.put(symbol.getSymbol(), symbolGroups);

			// 账户组品种配置信息
			bladeRedis.getHashOps().put(
				RedisKey.TRADE_GROUP_SYMBOL_CONF, symbol.getSymbol() + "-" + symbol.getAccountGroupId(),
				JSON.toJSONString(symbol.getSymbolConf()));
		}

		for (String symbol : symbolConfInfo.keySet()) {
			JSONObject symbolConf = symbolConfInfo.get(symbol);
			symbolConf.put("accountGroupIds", symbolGroupList.get(symbol));
			// 行情数据源品种配置信息
			bladeRedis.getHashOps().put(RedisKey.MARKET_SYMBOL_CONF, symbol, symbolConf.toJSONString());
		}

		log.info("更新交易品种配置Redis缓存");
	}

	@Override
	public IPage<AccountGroupSymbolsVO> selectAccountGroupSymbolsPage(IPage<AccountGroupSymbolsVO> page, AccountGroupSymbolsVO accountGroupSymbols) {
		return page.setRecords(baseMapper.selectAccountGroupSymbolsPage(page, accountGroupSymbols));
	}

}
