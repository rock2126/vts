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
package org.trade.core.api;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.enums.AccountFundTransfer;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.serviceUtils.ICommonService;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.serviceUtils.ISendMessageService;
import org.trade.core.vo.*;
import org.trade.core.vo.detail.AccountCountVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.*;
import org.trade.core.vo.save.HandRechargeVO;
import org.trade.core.vo.search.AccountSearchVO;
import org.trade.core.vo.search.AccountTradeSymbolListSearchVO;
import org.trade.core.vo.search.MoneyRecordsSearchVO;
import org.trade.core.wrapper.MoneyRecordsWrapper;
import org.trade.listener.feign.IOrderListenerClient;
import org.trade.market.vo.SymbolNewTickerVO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 交易账户 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/account")
@Tag(name = "交易账户接口")
public class AccountApiController extends BladeController {

	private final BladeRedis bladeRedis;
	private final ICacheService cacheService;
	private final IAccountService accountService;
	private final IAccountGroupService accountGroupService;
	private final IMoneyRecordsService moneyRecordsService;
	private final ICommonService commonService;
	private final ISendMessageService sendMessageService;
	private final IOrderListenerClient orderListenerClient;

	/**
	 * 交易账户 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:account:detail')")
	@Operation(summary = "交易账户-详情", description = "传入id")
	public R<AccountPageVO> detail(@Parameter(description = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		AccountPageVO accountDetail = accountService.getAccountDetail(id);
		AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(accountDetail.getAccountGroupId());
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
		accountDetail.setEnableQphbcfjy(accountGroup.getEnableQphbcfjy());
		Assert.isTrue(commonService.operateClientAuth(accountDetail.getClientId()), I18nUtil.language("validate.no_data_permission"));
		Assert.notNull(accountDetail, I18nUtil.language("validate.not_null", "accountDetail"));
		return R.data(accountDetail);
	}

	/**
	 * 交易账户 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:account:list')")
	@Operation(summary = "交易账户-分页", description = "传入account")
	public R<IPage<AccountPageVO>> list(AccountSearchVO accountSearch, Query query) {
		IPage<AccountPageVO> pages = accountService.selectAccountPage(Condition.getPage(query), accountSearch);
		return R.data(pages);
	}

	/**
	 * 交易账户 新增
	 */
	@ApiLog(value = "交易账户-新增")
	@PostMapping("/save")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:account:save')")
	@Operation(summary = "交易账户-新增", description = "传入account")
	public R save(@Valid @RequestBody AccountCreateVO accountCreate) {
		Assert.isTrue(commonService.operateClientAuth(accountCreate.getClientId()), I18nUtil.language("validate.no_data_permission"));
		return R.status(accountService.addAccount(accountCreate) != null);
	}

	/**
	 * 交易账户 修改
	 */
	@ApiLog(value = "交易账户-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('core:account:update')")
	@Operation(summary = "交易账户-修改", description = "传入account")
	public R update(@Valid @RequestBody AccountUpdateVO accountUpdate) {
		AccountEntity accountVerify = accountService.getById(accountUpdate.getId());
		Assert.isTrue(commonService.operateClientAuth(accountVerify.getClientId()), I18nUtil.language("validate.no_data_permission"));
		Assert.notNull(accountVerify, I18nUtil.language("validate.not_null", "account"));
		boolean update = accountService.accountUpdateLock(accountUpdate);

		// 账号状态变更发送消息 TODO 可删除
		if (accountUpdate.getStatus() != accountVerify.getStatus()) {
			sendMessageService.msgAccountStatus(accountUpdate.getId(), accountVerify.getClientId(), accountUpdate.getStatus());
		}
		return R.status(update);
	}

	/**
	 * 交易账户 删除
	 */
	@ApiLog(value = "交易账户-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('core:account:remove')")
	@Operation(summary = "交易账户-删除", description = "传入id")
	public R remove(@Parameter(description = "主键ID", required = true) @NotNull(message = "{param.not_null}") @RequestParam String id) {
		AccountEntity accountVerify = accountService.getById(id);
		Assert.isTrue(commonService.operateClientAuth(accountVerify.getClientId()), I18nUtil.language("validate.no_data_permission"));
		Assert.notNull(accountVerify, I18nUtil.language("validate.not_null", "account"));

		AccountUpdateVO accountUpdate = new AccountUpdateVO();
		accountUpdate.setId(accountVerify.getId());
		accountUpdate.setIsDeleted(true);
		boolean update = accountService.accountUpdateLock(accountUpdate);
		return R.status(update);
	}

	/**
	 * 交易账户 充值
	 */
	@ApiLog(value = "交易账户-充值")
	@PostMapping("/recharge")
	@ApiOperationSupport(order = 60)
	@PreAuth("hasPermission('core:account:recharge')")
	@Operation(summary = "交易账户-充值", description = "传入id")
	public R recharge(@Valid @RequestBody HandRechargeVO handRechargeVO) {
		AccountEntity account = accountService.getAccount(handRechargeVO.getAccountId());
		Assert.isTrue(commonService.operateClientAuth(account.getClientId()), I18nUtil.language("validate.no_data_permission"));
		String orderNo = handRechargeVO.getType() == MoneyRecordsType.DEPOSIT ? "manual:" + IdWorker.getIdStr() : null;
		AccountEntity accountEntity = accountService.accountChangeLock(handRechargeVO.getAccountId(), handRechargeVO.getType(), handRechargeVO.getMoney(), handRechargeVO.getRemark(), AuthUtil.getUserAccount(), orderNo);
		if (accountEntity != null) accountService.sendMessage(handRechargeVO, orderNo);
		return R.status(accountEntity != null);
	}

	/**
	 * 交易账户 模拟入金
	 */
	@ApiLog(value = "交易账户-模拟入金")
	@PostMapping("/rechargeSimulate")
	@ApiOperationSupport(order = 61)
	@PreAuth("hasPermission('core:account:rechargeSimulate')")
	@Operation(summary = "交易账户-模拟入金", description = "传入id")
	public R rechargeSimulate(@Valid @RequestBody HandRechargeVO handRechargeVO) {
		Assert.isTrue(handRechargeVO.getType() == MoneyRecordsType.DEPOSIT_SIMULATE, I18nUtil.language("core.only_simulation_recharge"));
		// 查看当天是否已模拟入金
		QueryWrapper<MoneyRecordsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("type", handRechargeVO.getType().getCode());
		queryWrapper.eq("account_id", handRechargeVO.getAccountId());
		queryWrapper.between("create_time", LocalDate.now().atStartOfDay(), LocalDateTime.now());
		long count = moneyRecordsService.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.simulated_deposit_today"));

		AccountEntity account = accountService.getById(handRechargeVO.getAccountId());
		AccountGroupEntity accountGroup = accountGroupService.getById(account.getAccountGroupId());
		Assert.isTrue(accountGroup.getIsSimulate(), I18nUtil.language("core.no_simulation_account"));
		Assert.isTrue(account.getClientId().equals(AuthUtil.getUserId()), I18nUtil.language("validate.no_data_permission"));
		AccountEntity accountEntity = accountService.accountChangeLock(handRechargeVO.getAccountId(), handRechargeVO.getType(), handRechargeVO.getMoney(), handRechargeVO.getRemark(), AuthUtil.getUserAccount(),null);

		return R.status(accountEntity != null);
	}

	/**
	 * 交易账户 统计
	 */
	@GetMapping("/count")
	@ApiOperationSupport(order = 70)
	@PreAuth("hasPermission('core:account:count')")
	@Operation(summary = "交易账户-统计", description = "传入id")
	public R<List<AccountCountVO>> count(@Parameter(description = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long accountId) {
		AccountEntity account = accountService.getAccount(accountId);
		Assert.isTrue(commonService.operateClientAuth(account.getClientId()), I18nUtil.language("validate.no_data_permission"));
		List<AccountCountVO> accountCountList = accountService.accountCount(accountId, null);
		return R.data(accountCountList);
	}

	/**
	 * 交易账户 品种及配置List
	 */
	@GetMapping("/tradeSymbolList")
	@ApiOperationSupport(order = 80)
	@PreAuth("hasPermission('core:account:tradeSymbolList')")
	@Operation(summary = "交易账户-品种及配置List", description = "传入")
	public R<List<SymbolsPageVO>> tradeSymbolList(@Valid AccountTradeSymbolListSearchVO accountTradeSymbolListSearch) {
		List<SymbolsPageVO> symbolsPage = accountService.accountTradeSymbolList(accountTradeSymbolListSearch.getAccountId(), accountTradeSymbolListSearch.getSymbol(),
			accountTradeSymbolListSearch.getSymbolPath(), accountTradeSymbolListSearch.getClassify());
		for (SymbolsPageVO symbolPage : symbolsPage) {
			// 最新Ticker【高开低收】
			SymbolNewTickerVO symbolNewTickerVO = (SymbolNewTickerVO) bladeRedis.getHashOps().get(RedisKey.MARKET_NEW_TICKER, symbolPage.getSymbol());
			symbolPage.setSymbolNewTicker(symbolNewTickerVO);
			// 最新行情
			String spreadPriceInfo = (String) bladeRedis.getHashOps().get(RedisKey.MARKET_SPREAD_PRICE, symbolPage.getSymbol() + "-" + symbolPage.getAccountGroupId());
			if (spreadPriceInfo != null && JSONObject.isValidObject(spreadPriceInfo)) {
				JSONObject spreadPriceJson = JSONObject.parseObject(spreadPriceInfo);
				symbolPage.setSymbolNewPrice(spreadPriceJson.getJSONObject("priceData"));
			}
		}
		// 券商回补的收盘双边价仅用于行情展示。按账户组批量读取，与可交易报价分开。
		if (!symbolsPage.isEmpty()) {
			List<String> fields = symbolsPage.stream().map(s -> s.getSymbol() + "-" + s.getAccountGroupId()).toList();
			List<String> closingQuotes = bladeRedis.getStringRedisTemplate().<String, String>opsForHash()
				.multiGet("market:display:closing-quotes", fields);
			for (int i = 0; i < fields.size(); i++) {
				String quote = closingQuotes.get(i);
				if (quote != null && JSONObject.isValidObject(quote)) {
					symbolsPage.get(i).setSymbolClosingQuote(JSONObject.parseObject(quote));
				}
			}
		}
		return R.data(symbolsPage);
	}

	/**
	 * 交易账户 资金划转
	 */
	@ApiLog(value = "交易账户-资金划转")
	@PostMapping("/transfer")
	@ApiOperationSupport(order = 90)
	@PreAuth("hasPermission('core:account:transfer')")
	@Operation(summary = "交易账户-资金划转", description = "传入id")
	public R transfer(@Valid @RequestBody AccountMoneyTransferVO accountMoneyTransferVO) {
		Assert.isTrue(!accountMoneyTransferVO.getToAccountId().equals(accountMoneyTransferVO.getFromAccountId()), I18nUtil.language("core.in_out_account_cannot_identical"));
		// 查询交易账户
		AccountPageVO fromAccountDetail = accountService.getAccountDetail(accountMoneyTransferVO.getFromAccountId());
		Assert.notNull(fromAccountDetail, I18nUtil.language("validate.not_null", "fromAccountDetail"));
		Assert.isTrue(fromAccountDetail.getFundTransfer() == AccountFundTransfer.ALLOWABLE, I18nUtil.language("core.out_account_not_allowed_transfer"));
		Assert.isTrue(!fromAccountDetail.getIsSimulate(), I18nUtil.language("core.simulation_account_not_transfer"));

		AccountPageVO toAccountDetail = accountService.getAccountDetail(accountMoneyTransferVO.getToAccountId());
		Assert.notNull(toAccountDetail, I18nUtil.language("validate.not_null", "toAccountDetail"));
		Assert.isTrue(toAccountDetail.getFundTransfer() == AccountFundTransfer.ALLOWABLE, I18nUtil.language("core.in_account_not_allowed_transfer"));
		Assert.isTrue(!toAccountDetail.getIsSimulate(), I18nUtil.language("core.simulation_account_not_transfer"));
		Assert.isTrue(fromAccountDetail.getClientId().equals(toAccountDetail.getClientId()), "");

		Assert.isTrue(commonService.operateClientAuth(fromAccountDetail.getClientId()), I18nUtil.language("validate.no_data_permission"));
		// 资金划转
		return R.status(accountService.moneyTransfer(accountMoneyTransferVO));
	}

	/**
	 * 资金变更记录 分页
	 */
	@GetMapping("/moneyRecords")
	@ApiOperationSupport(order = 100)
	@PreAuth("hasPermission('core:account:moneyRecords')")
	@Operation(summary = "资金变更记录-分页", description = "传入moneyRecords")
	public R<IPage<MoneyRecordsVO>> list(@Valid MoneyRecordsSearchVO moneyRecordsSearchVO, Query query) {
		Assert.isTrue(commonService.operateAccountAuth(moneyRecordsSearchVO.getAccountId()), I18nUtil.language("validate.no_data_permission"));

		QueryWrapper<MoneyRecordsEntity> queryWrapper = new QueryWrapper<>();
		// 判断客户权限
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		if (userRoleList.contains("client")){
			queryWrapper.eq("user_id", AuthUtil.getUserId());
		}
		if (moneyRecordsSearchVO.getAccountId() != null) queryWrapper.eq("account_id", moneyRecordsSearchVO.getAccountId());
		if (moneyRecordsSearchVO.getType() != null) queryWrapper.eq("type", moneyRecordsSearchVO.getType().getCode());
		if (moneyRecordsSearchVO.getStartTime() != null && moneyRecordsSearchVO.getEndTime() != null) queryWrapper.between("create_time", moneyRecordsSearchVO.getStartTime(), moneyRecordsSearchVO.getEndTime());
		queryWrapper.orderByDesc("create_time");
		queryWrapper.orderByDesc("id");
		IPage<MoneyRecordsEntity> pages = moneyRecordsService.page(Condition.getPage(query), queryWrapper);
		return R.data(MoneyRecordsWrapper.build().pageVO(pages));
	}

	/**
	 * 交易账户-盈亏
	 * @param accountId
	 * @return
	 */
	@ApiOperationSupport(order = 110)
	@GetMapping("/count/accountProfit")
	@Operation(summary = "交易账户-盈亏")
	public R<BigDecimal> accountProfit(@Parameter(description = "账户ID", required = true) @RequestParam(name = "accountId",required = true) Long accountId){
		// 查询交易账号盈亏
		R<BigDecimal> accountProfitR = orderListenerClient.accountProfit(accountId);
		BigDecimal profit = BigDecimal.ZERO;
		if (accountProfitR.isSuccess()) {
			BigDecimal bigDecimal = accountProfitR.getData();
			profit = null != accountProfitR.getData() ? bigDecimal : BigDecimal.valueOf(0);
		}
		return R.data(profit);
	}





}
