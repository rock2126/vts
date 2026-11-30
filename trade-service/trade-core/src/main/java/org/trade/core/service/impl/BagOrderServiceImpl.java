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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.trade.core.conf.StaticCache;
import org.trade.core.entity.*;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.OrderStatus;
import org.trade.core.enums.TradeDirection;
import org.trade.core.mapper.BagOrderMapper;
import org.trade.core.service.*;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.serviceUtils.IExchangeSettlementService;
import org.trade.core.serviceUtils.IMarginService;
import org.trade.core.serviceUtils.IRedisService;
import org.trade.core.vo.AccountHighVO;
import org.trade.core.vo.OrderHighVO;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.save.StopProfitLossVO;
import org.trade.core.vo.search.BagOrderSearchVO;
import org.trade.listener.feign.IHighRiskClient;
import org.trade.listener.feign.IOrderListenerClient;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 持仓订单 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@Service
public class BagOrderServiceImpl extends ServiceImpl<BagOrderMapper, BagOrderEntity> implements IBagOrderService {

	@Autowired
	private IRedisService redisService;
	@Autowired
	private ICacheService cacheService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private IAccountGroupService accountGroupService;
	@Autowired
	private IMarginService marginService;
	@Autowired
	private IHighRiskClient highRiskClient;
	@Autowired
	private IHolidayService holidayService;
	@Autowired
	private ISymbolsService symbolsService;
	@Autowired
	private IExchangeSettlementService exchangeSettlementService;
	@Autowired
	private InventoryFeeSettlementService inventoryFeeSettlementService;

	/**
	 * 持仓订单 列表
	 * @param page
	 * @param bagOrderSearch
	 * @return
	 */
	@Override
	public IPage<BagOrderPageVO> selectBagOrderPage(IPage<BagOrderPageVO> page, BagOrderSearchVO bagOrderSearch) {
		// 客户查询历史持仓时，加入可用历史查询条件
		Date usableTime = null;
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		if (bagOrderSearch.getStatus() == BagOrderStatus.FINISH) {
			if (userRoleList.contains("client")) {
				Assert.notNull(bagOrderSearch.getAccountId(), I18nUtil.language("param.not_null", "accountId"));
				AccountEntity account = accountService.getAccount(Long.valueOf(bagOrderSearch.getAccountId()));
				Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
				AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
				Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
				if (accountGroup.getUsableHistory() != null && accountGroup.getUsableHistory() > 0) {
					Date nowDate = new Date();
					usableTime = DateUtil.minusMonths(nowDate, accountGroup.getUsableHistory());
				}
			}
		}
		return page.setRecords(baseMapper.selectBagOrderPage(page, bagOrderSearch,
			userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null, usableTime));
	}

	/**
	 * 订单追加保证金
	 * @param bagOrderId
	 * @param tradeAccountId
	 * @param addMargin
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public Boolean addMarginLock(Long bagOrderId, Long tradeAccountId, BigDecimal addMargin) {
		BagOrderEntity bagOrder = super.getById(bagOrderId);
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		editMargin(bagOrder, addMargin);
		return true;
	}

	/**
	 * 订单提取保证金
	 * @param bagOrderId
	 * @param tradeAccountId
	 * @param extractMargin
	 * @return
	 */
	@Transactional
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public Boolean extractMarginLock(Long bagOrderId, Long tradeAccountId, BigDecimal extractMargin) {
		BagOrderEntity bagOrder = super.getById(bagOrderId);
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		// 计算订单最低保证金要求，判断是否可以扣除
		BigDecimal marginMin = marginService.computeOrderBaseMargin(bagOrder.getOrderVolume(), bagOrder.getLeverageMultiple(), bagOrder.getConf(), bagOrder.getStartPrice());
		log.info("提取订单保证金: {}, 订单最低保证金：{}", extractMargin, marginMin);
		Assert.isTrue(bagOrder.getOrderMargin().subtract(extractMargin).compareTo(marginMin) >= 0, I18nUtil.language("core.margin_insufficient"));

		editMargin(bagOrder, extractMargin.negate());
		return true;
	}

	/**
	 * 修改保证金
	 * @param bagOrder
	 * @param editMargin
	 */
	private void editMargin(BagOrderEntity bagOrder, BigDecimal editMargin) {
		// 扣除账户保证金
		// 查询账户信息
		AccountEntity account = accountService.getById(bagOrder.getTradeAccountId());
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
		// 判断保证金是否充足
		Assert.isTrue(account.getMoney().subtract(account.getMargin()).subtract(account.getIsolatedMargin()).compareTo(editMargin) >= 0, I18nUtil.language("core.margin_insufficient"));
		log.warn("【前】修改逐仓保证金：id：{}, margin: {}, isolatedMargin: {}", account.getId(), account.getMargin(), account.getIsolatedMargin());
		account.setIsolatedMargin(account.getIsolatedMargin().add(editMargin));
		boolean saveOrUpdate = accountService.saveOrUpdate(account);
		log.warn("【后】修改逐仓保证金：id：{}, margin: {}, isolatedMargin: {}", account.getId(), account.getMargin(), account.getIsolatedMargin());
		// websocket 交易账号同步, 清除缓存
		cacheService.clearAccount(bagOrder.getTradeAccountId());
		accountService.accountWsSync(account);

		// 修改订单保证金
		bagOrder.setOrderMargin(bagOrder.getOrderMargin().add(editMargin));
		log.info("扣除账户保证金: {}, {}; 修改后订单保证金: {}", bagOrder.getTradeAccountId(), editMargin, bagOrder.getOrderMargin());
		Assert.isTrue(super.saveOrUpdate(bagOrder), I18nUtil.language("return.save_fail"));

		// 更新redis
		redisService.updateBagOrder(bagOrder);
	}

	/**
	 * 记录库存费
	 * @param bagOrderId
	 * @param tradeAccountId
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public void recordInventoryFeesLock(Long bagOrderId, Long tradeAccountId) {
		BagOrderEntity bagOrder = super.getById(bagOrderId);
		if (bagOrder == null || bagOrder.getStatus() != BagOrderStatus.BAG) return;
		Assert.isTrue(tradeAccountId.equals(bagOrder.getTradeAccountId()), "Position/account mismatch");
		// The configured local rollover is 01:00 Asia/Shanghai. Never charge a position opened after it.
		ZonedDateTime now = ZonedDateTime.now(ZoneId.of("Asia/Shanghai"));
		LocalDate date = now.toLocalDate();
		java.time.Instant cutoff = date.atTime(1, 0).atZone(now.getZone()).toInstant();
		if (now.toInstant().isBefore(cutoff) || !bagOrder.getCreateTime().toInstant().isBefore(cutoff)) return;
		SymbolConfEntity symbolConf = JSON.parseObject(bagOrder.getConf(), SymbolConfEntity.class);
		JSONObject conf = JSON.parseObject(symbolConf.getHoldingCostConf());
		if (conf == null || !Boolean.TRUE.equals(conf.getBoolean("isEnable"))) return;
		// symbolIsHoliday returns true when trading is allowed (outside holidays).
		if (Boolean.FALSE.equals(conf.getBoolean("isHoliday")) && !holidayService.symbolIsHoliday(bagOrder.getSymbol())) return;
		BigDecimal nativeFees = calculateInventoryFees(bagOrder, symbolConf, date);
		String currency = symbolConf.getProfitCurrency();
		Assert.hasText(currency, "Inventory fee currency missing");
		BigDecimal usdFees = "USD".equalsIgnoreCase(currency) || nativeFees.signum() == 0 ? nativeFees
			: exchangeSettlementService.exchangeSettlementUsd(currency, nativeFees, "USD", null);
		Assert.notNull(usdFees, "Inventory fee conversion failed");
		boolean recorded = inventoryFeeSettlementService.record(bagOrder, date, currency, nativeFees, usdFees);
		// Also repair the cache on retry after a committed accrual whose cache refresh failed.
		BagOrderEntity latest = super.getById(bagOrderId);
		if (latest != null && latest.getStatus() == BagOrderStatus.BAG) redisService.updateBagOrder(latest);
		log.info("Inventory fee position={} date={} currency={} native={} usd={} recorded={}", bagOrderId, date, currency, nativeFees, usdFees, recorded);
	}

	/**
	 * 计算费用
	 * @param bagOrder
	 * @param symbolConf
	 */
	BigDecimal calculateInventoryFees(BagOrderEntity bagOrder, SymbolConfEntity symbolConf, LocalDate settlementDate) {
		JSONObject holdingCostConf = JSON.parseObject(symbolConf.getHoldingCostConf());
		BigDecimal fees = null;
		if (holdingCostConf.getString("type").equals("pointMode")) {	// 点模式
			// 查询品种小数位
			SymbolsEntity symbol = symbolsService.getSymbol(bagOrder.getSymbol());
			// 点价格（报价小数位）（0.1的5次方）
			BigDecimal dPrice = new BigDecimal("0.1").pow(symbol.getSymbolDecimal());
			// 公式 = 交易手数 * 合约大小 * 点价格（报价小数位） * 库存费
			fees = bagOrder.getOrderVolume().multiply(new BigDecimal(symbolConf.getContractSize())).multiply(dPrice)
				.multiply(holdingCostConf.getBigDecimal(bagOrder.getBuySell() == TradeDirection.BUY ? "buyBag" : "sellBag"));
		} else if (holdingCostConf.getString("type").equals("percentageMarketPrice")) {	// 以百分比形式，使用现价
			// 获取行情价格
			BigDecimal price = redisService.getPrice(bagOrder.getSymbol() + "-" + bagOrder.getAccountGroupId(), bagOrder.getBuySell());
			// 结算价格 * 合约单位 * 交易手数 * 库存费 / 100 / 360
			fees = price.multiply(new BigDecimal(symbolConf.getContractSize())
					.multiply(bagOrder.getOrderVolume())
					.multiply(holdingCostConf.getBigDecimal(bagOrder.getBuySell() == TradeDirection.BUY ? "buyBag" : "sellBag")))
				.divide(new BigDecimal(100), 8, BigDecimal.ROUND_DOWN)
				.divide(holdingCostConf.getBigDecimal("days"), 8, BigDecimal.ROUND_DOWN);
		} else if (holdingCostConf.getString("type").equals("percentageOpenPrice")) {	// 以百分比形式，使用开仓价
			// 开仓价格 * 合约单位 * 交易手数 * 库存费 / 100 / 360；
			fees = bagOrder.getStartPrice().multiply(new BigDecimal(symbolConf.getContractSize())
					.multiply(bagOrder.getOrderVolume())
					.multiply(holdingCostConf.getBigDecimal(bagOrder.getBuySell() == TradeDirection.BUY ? "buyBag" : "sellBag")))
				.divide(new BigDecimal(100), 8, BigDecimal.ROUND_DOWN)
				.divide(holdingCostConf.getBigDecimal("days"), 8, BigDecimal.ROUND_DOWN);
		}
		Assert.notNull(fees, "Unsupported inventory fee calculation mode");
		JSONObject multiplier = holdingCostConf.getJSONObject("multiplier");
		Assert.notNull(multiplier, "Inventory fee multipliers missing");
		BigDecimal dailyMultiplier = multiplier.getBigDecimal(settlementDate.getDayOfWeek().name());
		Assert.notNull(dailyMultiplier, "Inventory fee daily multiplier missing");
		return fees.multiply(dailyMultiplier);
	}


	/**
	 * 【全仓】查询客户高危交易账号
	 * @return
	 */
	@Override
	public List<AccountHighVO> crossHighAccount() {
		// 获取权限
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		Long loginUserId = userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null;
		// 查询权限范围内的高风险用户
		List<AccountHighVO> accountList = baseMapper.crossBagOrderAccount(loginUserId);
		// 查看全部高风险用户
		R<ConcurrentHashMap<Long, BigDecimal>> crossHighAccountR = highRiskClient.crossHighAccount();
		ConcurrentHashMap<Long, BigDecimal> crossHighAccount = crossHighAccountR.getData();
		// 匹配高风险用户
		ListIterator<AccountHighVO> accountHighListIterator = accountList.listIterator();
		while (accountHighListIterator.hasNext()) {
			AccountHighVO accountHigh = accountHighListIterator.next();
			if (crossHighAccount.containsKey(accountHigh.getAccountId())) {
				accountHigh.setMarginRatio(crossHighAccount.get(accountHigh.getAccountId()));
				accountHighListIterator.set(accountHigh);
			} else accountHighListIterator.remove();
		}
		return accountList;
	}

	/**
	 * 【逐仓】查询客户高危交易订单
	 * @return
	 */
	@Override
	public List<OrderHighVO> isolatedHighAccountOrder() {
		// 获取权限
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		Long loginUserId = userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null;
		// 查询权限范围内的高风险订单
		List<OrderHighVO> orderList = baseMapper.isolatedBagOrderAccountOrder(loginUserId);
		// 查看全部高风险用户
		R<ConcurrentHashMap<Long, BigDecimal>> isolatedHighBagOrderR = highRiskClient.isolatedHighBagOrder();
		ConcurrentHashMap<Long, BigDecimal> isolatedHighOrder = isolatedHighBagOrderR.getData();
		// 匹配高风险订单
		ListIterator<OrderHighVO> orderHighListIterator = orderList.listIterator();
		while (orderHighListIterator.hasNext()) {
			OrderHighVO orderHigh = orderHighListIterator.next();
			if (isolatedHighOrder.containsKey(orderHigh.getAccountId())) {
				orderHigh.setMarginRatio(isolatedHighOrder.get(Long.valueOf(orderHigh.getBagOrderId())));
				orderHighListIterator.set(orderHigh);
			} else orderHighListIterator.remove();
		}
		return orderList;
	}

	/**
	 * 更新Redis持仓单数据
	 * @param bagOrderId
	 * @param tradeAccountId
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public void updateRedisBagOrder(Long bagOrderId, Long tradeAccountId) {
		BagOrderEntity bagOrder = super.getById(bagOrderId);
		if (bagOrder != null) redisService.updateBagOrder(bagOrder);
	}

}
