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
package org.trade.core.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.vo.SocialProfitVO;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.AccountCreateVO;
import org.trade.core.vo.save.AccountMoneyTransferVO;
import org.trade.core.vo.save.AccountUpdateVO;
import org.trade.core.vo.save.HandRechargeVO;
import org.trade.core.vo.search.AccountSearchVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 交易账户 服务类
 *
 * @author trade
 * @since 2024-04-24
 */
public interface IAccountService extends IService<AccountEntity> {

	/**
	 * 保证金是否充足
	 * @param accountId
	 * @param marginType
	 * @param tradeRecordList
	 * @return
	 */
	Boolean isSufficientMargin(Long accountId, MarginType marginType, List<TradeRecordsEntity> tradeRecordList);

	/**
	 * 保证金是否充足
	 * @param account
	 * @param accountGroup
	 * @param marginType
	 * @param tradeRecordList
	 * @return
	 */
	Boolean isSufficientMargin(AccountEntity account, AccountGroupEntity accountGroup, MarginType marginType, List<TradeRecordsEntity> tradeRecordList);

	/**
	 * 更新保证金
	 * @param accountId
	 * @param marginType
	 * @param tradeRecords
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	void updateMarginLock(Long accountId, MarginType marginType, List<TradeRecordsEntity> tradeRecords, String symbolMarginExchangeRate);

	/**
	 * 获取账户详情信息
	 * @param accountId
	 * @return
	 */
	AccountPageVO getAccountDetail(Long accountId);

	/**
	 * 获取账户信息
	 * @param accountId
	 * @return
	 */
	AccountEntity getAccount(Long accountId);

	/**
	 * 新增账户
	 * @param accountCreate
	 * @return
	 */
	AccountEntity addAccount(AccountCreateVO accountCreate);

	/**
	 * 更新账户
	 * @param accountUpdate
	 * @return
	 */
	Boolean accountUpdateLock(AccountUpdateVO accountUpdate);

	/**
	 * 账户金额变更
	 * @param accountId
	 * @param moneyRecordsType
	 * @param money
	 * @param remark
	 * @param operationUser
	 * @return
	 */
	AccountEntity accountChangeLock(Long accountId, MoneyRecordsType moneyRecordsType, BigDecimal money, String remark, String operationUser,String orderNo);

	/**
	 * 账户统计
	 * @param accountId
	 * @param clientId
	 * @return
	 */
	List<AccountCountVO> accountCount(Long accountId, Long clientId);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param accountSearch
	 * @return
	 */
	IPage<AccountPageVO> selectAccountPage(IPage<AccountPageVO> page, AccountSearchVO accountSearch);

	/**
	 * 获取账户交易品种信息
	 * @param accountId
	 * @param symbol
	 * @param symbolPath
	 * @param classify
	 * @return
	 */
	List<SymbolsPageVO> accountTradeSymbolList(Long accountId, String symbol, String symbolPath, String classify);

	/**
	 * 资金划转
	 * @param accountMoneyTransfer
	 * @return
	 */
	Boolean moneyTransfer(AccountMoneyTransferVO accountMoneyTransfer);

	/**
	 * 交易账户变更Websocket同步
	 * @param accountId
	 */
	void accountWsSync(Long accountId);

	/**
	 * 交易账户变更Websocket同步
	 * @param account
	 */
	void accountWsSync(AccountEntity account);

	/**
	 * 账户总交易量（限价+持仓）
	 * @param accountId
	 * @param symbol
	 */
	BigDecimal totalTradeValue(Long accountId, String symbol);

	/**
	 * 跟单分润
	 * @param followProfitVO
	 * @return
	 */
	Boolean followProfit(SocialProfitVO followProfitVO);

	default void sendMessage(HandRechargeVO handRechargeVO) {
		sendMessage(handRechargeVO, null);
	}

	void sendMessage(HandRechargeVO handRechargeVO, String orderNo);
}
