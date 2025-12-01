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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.TradeType;
import org.trade.core.mapper.TradeRecordsMapper;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.ITradeRecordsService;
import org.trade.core.vo.CollectTradeAmountVO;
import org.trade.core.vo.TradeRecordCountVO;
import org.trade.core.vo.page.TradeRecordsPageVO;
import org.trade.core.vo.search.TradeRecordsSearchVO;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 成交记录 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@Service
public class TradeRecordsServiceImpl extends ServiceImpl<TradeRecordsMapper, TradeRecordsEntity> implements ITradeRecordsService {

	@Autowired
	private IAccountService accountService;
	@Autowired
	private IAccountGroupService accountGroupService;

	/**
	 * 成交记录 列表
	 * @param page
	 * @param tradeRecordsSearch
	 * @return
	 */
	@Override
	public IPage<TradeRecordsPageVO> selectTradeRecordsPage(IPage<TradeRecordsPageVO> page, TradeRecordsSearchVO tradeRecordsSearch) {
		// 客户查询时，加入可用历史查询条件
		Date usableTime = null;
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		if (userRoleList.contains("client")) {
			Assert.notNull(tradeRecordsSearch.getAccountId(), I18nUtil.language("param.not_null", "accountId"));
			AccountEntity account = accountService.getAccount(Long.valueOf(tradeRecordsSearch.getAccountId()));
			Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
			AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
			Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
			if (accountGroup.getUsableHistory() != null && accountGroup.getUsableHistory() > 0) {
				Date nowDate = new Date();
				usableTime = DateUtil.minusMonths(nowDate, accountGroup.getUsableHistory());
			}
		}
		return page.setRecords(baseMapper.selectTradeRecordsPage(page, tradeRecordsSearch,
			userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null, usableTime));
	}

	/**
	 * 统计持仓订单的成交记录
	 * @param orderId
	 * @param bagOrderId
	 * @param inOut
	 * @return
	 */
	@Override
	public TradeRecordCountVO tradeRecordCount(Long orderId, Long bagOrderId, TradeType inOut) {
		TradeRecordCountVO tradeRecordCountVO = baseMapper.tradeRecordCount(orderId, bagOrderId, inOut);
		return tradeRecordCountVO;
	}

	/**
	 * 采集交易额
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	@Override
	public CollectTradeAmountVO collectTradeAmount(LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.collectTradeAmount(startTime, endTime);
	}

}
