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
package org.trade.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.core.entity.AccountEntity;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.search.AccountSearchVO;
import org.trade.core.vo.search.AccountTradeSymbolListSearchVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易账户 Mapper 接口
 *
 * @author trade
 * @since 2024-04-24
 */
public interface AccountMapper extends BaseMapper<AccountEntity> {

	/**
	 * 自定义分页
	 * @param page
	 * @param accountSearch
	 * @param operationId
	 * @return
	 */
	List<AccountPageVO> selectAccountPage(IPage page, AccountSearchVO accountSearch, Long operationId);

	/**
	 * 账号交易品种
	 * @param accountGroupId
	 * @param symbol
	 * @param symbolPath
	 * @param classify
	 * @return
	 */
	List<SymbolsPageVO> accountTradeSymbolList(Long accountGroupId, String symbol, String symbolPath, String classify);

	/**
	 * 交易账号统计
	 * @param accountId
	 * @param clientId
	 * @return
	 */
	List<AccountCountVO> accountCount(Long accountId, Long clientId);

	/**
	 * 账户总交易量（限价+持仓）
	 * @param accountId
	 * @return
	 */
	BigDecimal totalTradeValue(Long accountId, String symbol);
}
