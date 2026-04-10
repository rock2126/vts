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
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import org.trade.core.conf.StaticCache;
import org.trade.core.dto.BagOrderCreateDTO;
import org.trade.core.dto.TradeRecordsCreateDTO;
import org.trade.core.entity.*;
import org.trade.core.enums.*;
import org.trade.core.mapper.OrdersMapper;
import org.trade.core.service.*;
import org.trade.core.serviceUtils.*;
import org.trade.core.vo.detail.BagOrderDetailVO;
import org.trade.core.vo.detail.OrdersDetailVO;
import org.trade.core.vo.detail.TradeRecordsDetailVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.page.OrdersPageVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderEditVO;
import org.trade.core.vo.save.StopProfitLossVO;
import org.trade.core.vo.search.OrdersSearchVO;
import org.trade.market.feign.IHedgeClient;
import org.trade.market.vo.HedgeOrderVO;

import javax.swing.*;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.StampedLock;

/**
 * 订单 服务实现类
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@Service
@EnableAsync
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, OrdersEntity> implements IOrdersService {

	private static final ConcurrentHashMap<String, StampedLock> locks = new ConcurrentHashMap<>();

	@Autowired
	private IRedisService redisService;
	@Autowired
	private ICacheService cacheService;
	@Autowired
	private IMarginService marginService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private IAccountGroupService accountGroupService;
	@Autowired
	private ISymbolsService symbolsService;
	@Autowired
	private ITradeRecordsService tradeRecordsService;
	@Autowired
	private IBagOrderService bagOrderService;
	@Autowired
	private RabbitTemplate rabbitTemplate;
	@Autowired
	private ISendMessageService sendMessageService;
	@Autowired
	private ITradeService tradeService;
	@Autowired
	private ITradeValidateService tradeValidateService;
	@Autowired
	private IHedgeClient hedgeClient;

	/**
	 * 订单全部详情
	 * @param id
	 * @return
	 */
	@Override
	public BagOrderDetailVO allDetail(Long id) {
		BagOrderDetailVO bagOrderDetail = new BagOrderDetailVO();
		// 查询持仓单
		BagOrderEntity bagOrderEntity = bagOrderService.getById(id);
		Assert.notNull(bagOrderEntity, I18nUtil.language("validate.not_null", "bagOrder"));
		BeanUtils.copyProperties(bagOrderEntity, bagOrderDetail);
		bagOrderDetail.setConf(null);

		// 查询用户信息
		AccountPageVO accountDetail = accountService.getAccountDetail(bagOrderEntity.getTradeAccountId());
		bagOrderDetail.setAccountDetail(accountDetail);

		// 查询订单
		QueryWrapper<OrdersEntity> ordersQW = new QueryWrapper<>();
		ordersQW.eq("trade_account_id", bagOrderDetail.getTradeAccountId());
		ordersQW.like("bag_order_ids", bagOrderDetail.getId());
		List<OrdersEntity> ordersList = super.list(ordersQW);
		if (Func.isNotEmpty(ordersList)) {
			for (OrdersEntity ordersEntity : ordersList) {
				OrdersDetailVO ordersDetail = new OrdersDetailVO();
				BeanUtils.copyProperties(ordersEntity, ordersDetail);
				ordersDetail.setConf(null);
				// 查询成交记录
				QueryWrapper<TradeRecordsEntity> tradeRecordsQW = new QueryWrapper<>();
				tradeRecordsQW.eq("trade_account_id", bagOrderDetail.getTradeAccountId());
				tradeRecordsQW.eq("bag_order_id", bagOrderDetail.getId());
				tradeRecordsQW.eq("order_id", ordersEntity.getId());
				List<TradeRecordsEntity> tradeRecordsList = tradeRecordsService.list(tradeRecordsQW);
				if (Func.isNotEmpty(tradeRecordsList)) {
					for (TradeRecordsEntity tradeRecordsEntity : tradeRecordsList) {
						// 保存成交记录
						TradeRecordsDetailVO tradeRecordsDetail = new TradeRecordsDetailVO();
						BeanUtils.copyProperties(tradeRecordsEntity, tradeRecordsDetail);
						ordersDetail.getTradeRecordsInfo().add(tradeRecordsDetail);
					}
				}
				// 保存订单
				bagOrderDetail.getOrdersInfo().add(ordersDetail);
			}
		}
		return bagOrderDetail;
	}

	/**
	 * 计算新订单保证金
	 * @param orderCreate
	 * @return
	 */
	@Override
	public BigDecimal newOrderMargin(OrderCreateVO orderCreate) {
		AccountEntity account = accountService.getAccount(orderCreate.getTradeAccountId());
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
		AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));

		// 查询验证交易账号是否可以交易该品种
		SymbolConfEntity symbolConf = accountGroupService.getSymbolConf(account.getAccountGroupId(), orderCreate.getSymbol());
		Assert.notNull(symbolConf, I18nUtil.language("core.account_cannot_trade_symbol"));

		// 组合成交记录
		TradeRecordsCreateDTO tradeRecordsCreateDTO = new TradeRecordsCreateDTO();
		BeanUtils.copyProperties(orderCreate, tradeRecordsCreateDTO);
		tradeRecordsCreateDTO.setOrderVolume(orderCreate.getOrderVolume());
		tradeRecordsCreateDTO.setTradeVolume(orderCreate.getOrderVolume());
		tradeRecordsCreateDTO.setTradeAccountGroupId(accountGroup.getId());
		tradeRecordsCreateDTO.setMode(accountGroup.getOrderMode());
		tradeRecordsCreateDTO.setConf(JSON.toJSONString(symbolConf));
		BagOrderEntity tradeBagOrder = tradeService.tradeBagOrder(tradeRecordsCreateDTO);
		List<TradeRecordsEntity> tradeRecordsValidateList = tradeService.tradeRecordsCreate(tradeBagOrder, tradeRecordsCreateDTO, null, false);

		// 判断保证金类型
		BigDecimal orderMargin = null;
		if (orderCreate.getMarginType() == MarginType.ISOLATED_MARGIN) {
			BigDecimal allMargin = marginService.accountIsolatedMargin(orderCreate.getTradeAccountId(), tradeRecordsValidateList);
			orderMargin = allMargin.subtract(account.getIsolatedMargin());
		} else {
			BigDecimal allMargin = marginService.accountCrossMargin(orderCreate.getTradeAccountId(), tradeRecordsValidateList);
			orderMargin = allMargin.subtract(account.getMargin());
		}
		return orderMargin;
	}

	/**
	 * 限价单
	 * @param orderCreate
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#orderCreate.tradeAccountId") // TODO RedisLock 账户公平锁
	public OrdersEntity limitOrderLock(OrderCreateVO orderCreate) {
		StopWatch createOrderWatch001 = new StopWatch();
		StopWatch createOrderWatch002 = new StopWatch();
		StopWatch createOrderWatch003 = new StopWatch();
		StopWatch createOrderWatch = new StopWatch();
		createOrderWatch.start();

		createOrderWatch001.start();
		// 获取基础信息 TODO 账户、账户组、品种、配置、价格统一获取
		Long accountGroupId = StaticCache.accountGroupIdMap.get(orderCreate.getTradeAccountId());
		if (accountGroupId == null) {
			AccountEntity accountEntity = accountService.getAccount(orderCreate.getTradeAccountId());
			accountGroupId = accountEntity.getAccountGroupId();
		}
		Object baseInfoStr = redisService.orderBaseInfo(orderCreate.getTradeAccountId(), accountGroupId, orderCreate.getSymbol());
		JSONArray baseInfoJson = JSONArray.parseArray(baseInfoStr.toString());
		AccountEntity account = baseInfoJson.getObject(0, AccountEntity.class);
		if (account == null) account = accountService.getAccount(orderCreate.getTradeAccountId());
		AccountGroupEntity accountGroup = baseInfoJson.getObject(1, AccountGroupEntity.class);
		if (accountGroup == null) accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
		SymbolsEntity symbol = baseInfoJson.getObject(2, SymbolsEntity.class);
		if (symbol == null) symbol = symbolsService.getSymbol(orderCreate.getSymbol());
		SymbolConfEntity symbolConf = baseInfoJson.getObject(3, SymbolConfEntity.class);
		if (symbolConf == null) symbolConf = accountGroupService.getSymbolConf(account.getAccountGroupId(), orderCreate.getSymbol());
		JSONObject priceInfo = baseInfoJson.getJSONObject(4);
		JSONObject priceJson = null;
		if (priceInfo != null && priceInfo.containsKey("priceData")) priceJson = priceInfo.getJSONObject("priceData");
		// 基础信息验证
		tradeValidateService.baseInfoValidate(account, accountGroup, symbol, symbolConf, priceJson);

		// TODO 判断金额是否充足
		// 生成成交记录，生成成交记录时更新保证金
//		TradeRecordsCreateDTO tradeRecordsCreateDTO = new TradeRecordsCreateDTO();
//		BeanUtils.copyProperties(orderCreate, tradeRecordsCreateDTO);
//		tradeRecordsCreateDTO.setOrderVolume(orderCreate.getOrderVolume());
//		tradeRecordsCreateDTO.setTradeVolume(orderCreate.getOrderVolume());
//		tradeRecordsCreateDTO.setTradeAccountGroupId(accountGroup.getId());
//		tradeRecordsCreateDTO.setMode(accountGroup.getOrderMode());
//		tradeRecordsCreateDTO.setConf(JSON.toJSONString(symbolConf));
//		BagOrderEntity tradeBagOrder = tradeService.tradeBagOrder(tradeRecordsCreateDTO);
//		List<TradeRecordsEntity> tradeRecordsValidateList = tradeService.tradeRecordsCreate(tradeBagOrder, tradeRecordsCreateDTO, null, false);
//		// 判断保证金是否充足, 平仓除外
//		if (orderCreate.getExecuteOrderId() == null) {
//			Boolean sufficientMargin = accountService.isSufficientMargin(account, accountGroup, orderCreate.getMarginType(), tradeRecordsValidateList);
//			Assert.isTrue(sufficientMargin, I18nUtil.language("core.margin_insufficient"));
//		}
		createOrderWatch001.stop();

		createOrderWatch002.start();
		// 创建委托订单
		OrdersEntity order = createOrder(orderCreate, account, accountGroup, symbol, symbolConf, priceJson);
		createOrderWatch002.stop();

		createOrderWatch003.start();
		tradeService.tradeDelay(account.getClientId());		// 延迟获取价格成交
		// 保存委托订单
		boolean save = super.save(order);
		Assert.isTrue(save, I18nUtil.language("core.order_create_fail"));
		// 限价单、停损单、止盈止损单存储 Rrdis
		redisService.addLimitOrder(order, accountGroup.getId());
		// 异步发送 websocket 限价订单变更信息
		tradeService.orderWsSync(order.getTradeAccountId(), WsOrderSyncType.LIMIT_ORDER);
		// 发送站内信
		sendMessageService.msgOrderCreate(account.getClientId(), order.getId());
		createOrderWatch003.stop();

		createOrderWatch.stop();
		log.warn("--- 限价单耗时：{} 秒, 获取基础信息：{} 秒，创建委托订单：{} 秒，保存委托订单：{} 秒", createOrderWatch.getTotalTimeSeconds(),
			createOrderWatch001.getTotalTimeSeconds(), createOrderWatch002.getTotalTimeSeconds(), createOrderWatch003.getTotalTimeSeconds());

		return order;
	}

	/**
	 * 市价单
	 * @param orderCreate
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#orderCreate.tradeAccountId") // TODO RedisLock 账户公平锁
	public OrdersEntity marketOrderLock(OrderCreateVO orderCreate) {
		StopWatch tradeOrderWatch001 = new StopWatch();
		StopWatch tradeOrderWatch002 = new StopWatch();
		StopWatch tradeOrderWatch003 = new StopWatch();
		StopWatch tradeOrderWatch = new StopWatch();
		tradeOrderWatch.start();

		tradeOrderWatch001.start();
		// 获取基础信息 TODO 账户、账户组、品种、配置、价格统一获取
		Long accountGroupId = StaticCache.accountGroupIdMap.get(orderCreate.getTradeAccountId());
		if (accountGroupId == null) {
			AccountEntity accountEntity = accountService.getAccount(orderCreate.getTradeAccountId());
			accountGroupId = accountEntity.getAccountGroupId();
		}
		Object baseInfoStr = redisService.orderBaseInfo(orderCreate.getTradeAccountId(), accountGroupId, orderCreate.getSymbol());
		JSONArray baseInfoJson = JSONArray.parseArray(baseInfoStr.toString());
		AccountEntity account = baseInfoJson.getObject(0, AccountEntity.class);
		if (account == null) account = accountService.getAccount(orderCreate.getTradeAccountId());
		AccountGroupEntity accountGroup = baseInfoJson.getObject(1, AccountGroupEntity.class);
		if (accountGroup == null) accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
		SymbolsEntity symbol = baseInfoJson.getObject(2, SymbolsEntity.class);
		if (symbol == null) symbol = symbolsService.getSymbol(orderCreate.getSymbol());
		SymbolConfEntity symbolConf = baseInfoJson.getObject(3, SymbolConfEntity.class);
		if (symbolConf == null) symbolConf = accountGroupService.getSymbolConf(account.getAccountGroupId(), orderCreate.getSymbol());
		JSONObject priceInfo = baseInfoJson.getJSONObject(4);
		JSONObject priceJson = null;
		if (priceInfo != null && priceInfo.containsKey("priceData")) priceJson = priceInfo.getJSONObject("priceData");
		// 基础信息验证
		tradeValidateService.baseInfoValidate(account, accountGroup, symbol, symbolConf, priceJson);
		tradeOrderWatch001.stop();

		tradeOrderWatch002.start();
		// 创建委托订单
		OrdersEntity order = createOrder(orderCreate, account, accountGroup, symbol, symbolConf, priceJson);
		tradeOrderWatch002.stop();

		tradeOrderWatch003.start();
		// 成交订单
		tradeService.tradeDelay(account.getClientId());		// 延迟获取价格成交
		tradeOrder(order, account, accountGroup, symbolConf, null);
		tradeOrderWatch003.stop();

		tradeOrderWatch.stop();
		log.warn("--- 市价单完成耗时：{} 秒, 获取基础信息：{} 秒，创建委托订单：{} 秒，成交订单：{} 秒", tradeOrderWatch.getTotalTimeSeconds(),
			tradeOrderWatch001.getTotalTimeSeconds(), tradeOrderWatch002.getTotalTimeSeconds(), tradeOrderWatch003.getTotalTimeSeconds());

		return order;
	}

	/**
	 * 创建委托订单
	 * @param orderCreate
	 * @param account
	 * @param accountGroup
	 * @param symbol
	 * @param symbolConf
	 * @param priceJson
	 * @return
	 */
	private OrdersEntity createOrder(OrderCreateVO orderCreate, AccountEntity account, AccountGroupEntity accountGroup, SymbolsEntity symbol, SymbolConfEntity symbolConf, JSONObject priceJson) {

		log.warn("-------------------------------- 创建委托单 --------------------------------");
		log.warn("--- 创建参数：{}", JSON.toJSONString(orderCreate));

		BigDecimal orderMargin = BigDecimal.ZERO;
		// 携带执行订单号的订单为平仓订单，交易方向与持仓单方向必须相反， 交易手数必须小于等于持仓单，可不验证条件和保证金
		if (orderCreate.getExecuteOrderId() != null) {
			// 如果携带了执行订单号，则说明这是一个平仓单，查询出持仓订单信息，判断交易方向与持仓单方向必须相反， 判断交易手数必须小于等于持仓单，可不验证条件和保证金
			BagOrderEntity bagOrder = redisService.getBagOrder(orderCreate.getSymbol(), accountGroup.getId(), orderCreate.getExecuteOrderId());
			Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
			Assert.isTrue(bagOrder.getStatus() == BagOrderStatus.BAG, I18nUtil.language("core.bag_order_finish"));
			Assert.isTrue(orderCreate.getBuySell() != bagOrder.getBuySell(), I18nUtil.language("core.buy_sell_direction_fail"));
			Assert.isTrue(orderCreate.getOrderVolume().compareTo(bagOrder.getOrderVolume()) <= 0, I18nUtil.language("core.trade_less_bag_volume"));

			// 同步持仓单信息到订单创建
			orderCreate.setTradeAccountId(bagOrder.getTradeAccountId());
			orderCreate.setSymbol(bagOrder.getSymbol());
			orderCreate.setMarginType(bagOrder.getMarginType());
			orderCreate.setLeverageMultiple(bagOrder.getLeverageMultiple());
			orderCreate.setTakeProfit(null);
			orderCreate.setStopLoss(null);

			// 判断交易时间和假期
			tradeValidateService.tradeTimeValidate(orderCreate.getType(), orderCreate.getCreateReason(), symbol.getSymbol(), symbolConf);
			// 最高报价延迟
			Long nowTime = System.currentTimeMillis();
			Long priceTime = priceJson.getLong("id");
			Assert.isTrue((nowTime - priceTime) < (symbolConf.getQuotationDelay() * 1000), I18nUtil.language("core.market_delay_pause_trade"));

			// 判断交易许可
			if (orderCreate.getType() != OrderType.STOP_LOSS_ORDER && orderCreate.getType() != OrderType.TAKE_PROFIT_ORDER)
				Assert.isTrue(symbolConf.getTradeLicense() != TradeLicense.DISABLED, I18nUtil.language("core.symbol_prohibit_trade"));
			else {
				// 【止盈止损订单】判断是否重复下单，如果携带持仓订单号则查询同参数是否有一样的订单正在委托, 【优化】索引 idx_order_repeat_count TODO 修改查询需要调整索引
				QueryWrapper<OrdersEntity> repeatOrderQW = new QueryWrapper<>();
				repeatOrderQW.eq("trade_account_id", orderCreate.getTradeAccountId());
				repeatOrderQW.eq("execute_order_id", orderCreate.getExecuteOrderId());
				repeatOrderQW.eq("symbol", orderCreate.getSymbol());
				repeatOrderQW.eq("buy_sell", orderCreate.getBuySell().getCode());
				repeatOrderQW.eq("type", orderCreate.getType().getCode());
				repeatOrderQW.eq("order_volume", orderCreate.getOrderVolume());
				repeatOrderQW.eq("status", OrderStatus.ENTRUST.getCode());
				long repeatOrderCount = super.count(repeatOrderQW);
				Assert.isTrue(repeatOrderCount == 0, I18nUtil.language("core.in_process"));
			}
		} else {
			// 验证下单条件
			tradeValidateService.validate(orderCreate, account, accountGroup, symbol, priceJson, symbolConf);
			// 逐仓情况下，判断逐仓是否开启，逐仓单需要计算保证金
			if (orderCreate.getMarginType() == MarginType.ISOLATED_MARGIN) {
				Assert.isTrue(accountGroup.getEnableIsolated(), I18nUtil.language("core.not_open_isolated"));
				BigDecimal price = orderCreate.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("sell") : priceJson.getBigDecimal("buy");
				orderMargin = marginService.computeOrderBaseMargin(orderCreate.getOrderVolume(), orderCreate.getLeverageMultiple(), symbolConf, price);
			}
		}
		log.warn("--- 交易品种配置：{}", JSON.toJSONString(symbolConf));

		// 查询结汇产品
		if (!symbolConf.getProfitCurrency().equals(accountGroup.getCurrencyUnit())) {
			SymbolsEntity symbolES = symbolsService.getSymbol(symbolConf.getProfitCurrency() + accountGroup.getCurrencyUnit());
			if (symbolES == null) symbolES = symbolsService.getSymbol(accountGroup.getCurrencyUnit() + symbolConf.getProfitCurrency());
			Assert.notNull(symbolES, I18nUtil.language("validate.no_foreign_exchange"));
		}
		if (!symbolConf.getPrepaymentCurrency().equals(accountGroup.getCurrencyUnit())) {
			SymbolsEntity symbolES = symbolsService.getSymbol(symbolConf.getPrepaymentCurrency() + accountGroup.getCurrencyUnit());
			if (symbolES == null) symbolES = symbolsService.getSymbol(accountGroup.getCurrencyUnit() + symbolConf.getPrepaymentCurrency());
			Assert.notNull(symbolES, I18nUtil.language("validate.no_foreign_exchange"));
		}

		// 创建委托单
		OrdersEntity order = new OrdersEntity();
		BeanUtils.copyProperties(orderCreate, order);
		order.setMode(accountGroup.getOrderMode());
		order.setOrderMargin(orderMargin);
		if (order.getCreateReason() == null) {	// 创建原因
			if (account.getClientId().equals(AuthUtil.getUserId())) {
				order.setCreateReason(OrderCreateReason.CLIENT);
				order.setOperatorId(AuthUtil.getUserId());
			} else if (!account.getClientId().equals(AuthUtil.getUserId())) {
				order.setCreateReason(OrderCreateReason.MANAGER);
				order.setOperatorId(AuthUtil.getUserId());
			} else {
				order.setCreateReason(OrderCreateReason.SYSTEM);
			}
		}
		order.setUserId(account.getClientId());
		order.setConf(JSON.toJSONString(symbolConf));
		order.setStatus(OrderStatus.ENTRUST);
		order.setTradeAmount(BigDecimal.ZERO);	// 交易额
		// 固定预付款，固定杠杆，浮动杠杆记录杠杆倍数值
		JSONObject marginConf = JSON.parseObject(symbolConf.getPrepaymentConf());
		if (marginConf.getString("mode").equals("fixed_margin")) {	// 固定保证金
			order.setLeverageMultiple(null);
		} else if (marginConf.getString("mode").equals("fixed_leverage")){	// 固定杠杆
			JSONObject fixedLeverage = marginConf.getJSONObject(marginConf.getString("mode"));
			order.setLeverageMultiple(fixedLeverage.getInteger("leverage_multiple"));
		} else if (marginConf.getString("mode").equals("float_leverage")){	// 浮动杠杆
			Assert.isTrue(orderCreate.getLeverageMultiple()!=null && orderCreate.getLeverageMultiple()>0, I18nUtil.language("core.lever_multiple_set_fail"));
			order.setLeverageMultiple(orderCreate.getLeverageMultiple());
		}
		// 止盈止损单设置bagOrderIds
		if (orderCreate.getType() == OrderType.STOP_LOSS_ORDER || orderCreate.getType() == OrderType.TAKE_PROFIT_ORDER)
			order.setBagOrderIds(String.valueOf(orderCreate.getExecuteOrderId()));

		return order;
	}

	/**
	 * 成交订单
	 * @param orderId
	 * @param tradeAccountId
	 * @param priceData
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public void tradeOrderLock(Long orderId, Long tradeAccountId, JSONObject priceData) {
		OrdersEntity order = super.getById(orderId);
		AccountEntity account = accountService.getAccount(tradeAccountId);
		AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
		SymbolConfEntity symbolConf = JSON.parseObject(order.getConf(), SymbolConfEntity.class);
		tradeOrder(order, account, accountGroup, symbolConf, priceData);
	}

	/**
	 * 成交订单
	 * @param order
	 * @param account
	 * @param accountGroup
	 * @param symbolConf
	 * @param priceData
	 */
	private void tradeOrder(OrdersEntity order, AccountEntity account, AccountGroupEntity accountGroup, SymbolConfEntity symbolConf, JSONObject priceData) {
		log.warn("================================ 成交订单 ================================");
		if (priceData != null) log.warn("=== 限价单成交价格：{}", priceData.toJSONString());
		log.warn("=== 待成交委托单：{}", order.inputLog());

		BagOrderEntity bagOrder = null;
		BigDecimal takeProfit = null;
		BigDecimal stopLoss = null;
		if (order != null && order.getStatus() == OrderStatus.ENTRUST) {
			JSONObject exchangeRateJson = new JSONObject();
			// 记录保证金汇率 (保证金汇率不需转换就不执行)
			String symbolMarginExchangeRate = null;
			if (!symbolConf.getPrepaymentCurrency().equals("USD")) symbolMarginExchangeRate = tradeService.exchangeRate(exchangeRateJson, symbolConf.getPrepaymentCurrency(), "margin");
			// 记录盈利汇率 (盈利汇率不需转换就不执行)
			String symbolProfitExchangeRate = null;
			if (!symbolConf.getProfitCurrency().equals("USD")) symbolProfitExchangeRate = tradeService.exchangeRate(exchangeRateJson, symbolConf.getProfitCurrency(), "profit");
			String exchangeRateStr = exchangeRateJson.containsKey("margin") || exchangeRateJson.containsKey("profit") ? exchangeRateJson.toJSONString() : null;

			// 生成成交记录，生成成交记录时更新保证金
			TradeRecordsCreateDTO tradeRecordsCreateDTO = new TradeRecordsCreateDTO();
			BeanUtils.copyProperties(order, tradeRecordsCreateDTO);
			tradeRecordsCreateDTO.setExchangeRate(exchangeRateStr);
			tradeRecordsCreateDTO.setOrderVolume(order.getOrderVolume());
			tradeRecordsCreateDTO.setTradeVolume(order.getOrderVolume().subtract(order.getTradingVolume() == null ? BigDecimal.ZERO : order.getTradingVolume()));
			tradeRecordsCreateDTO.setTradeAccountGroupId(account.getAccountGroupId());
			tradeRecordsCreateDTO.setOrderId(order.getId());
			bagOrder = tradeService.tradeBagOrder(tradeRecordsCreateDTO);
			List<TradeRecordsEntity> tradeRecordsUpdateList = tradeService.tradeRecordsCreate(bagOrder, tradeRecordsCreateDTO, priceData, true);
			// 判断保证金是否充足, 平仓除外
			if (order.getExecuteOrderId() == null) {
				Boolean sufficientMargin = accountService.isSufficientMargin(account, accountGroup, order.getMarginType(), tradeRecordsUpdateList);
				Assert.isTrue(sufficientMargin, I18nUtil.language("core.margin_insufficient"));
			}

			if ((tradeRecordsUpdateList == null || tradeRecordsUpdateList.size() == 0) && order.getType() != OrderType.MARKET_ORDER) {
				// 订单未全部成交，更新reids，重新监控
				redisService.addLimitOrder(order, account.getAccountGroupId());
			} else {
				// 根据成交记录更新持仓单
				bagOrder = tradeService.updateBagOrder(bagOrder, tradeRecordsUpdateList,
					new BagOrderCreateDTO(
						account.getAccountGroupId(),
						order.getMode(),
						order.getMarginType(),
						order.getOrderMargin(),
						exchangeRateStr,
						order.getTakeProfit(),
						order.getStopLoss(),
						order.getLeverageMultiple(),
						order.getConf()),
					symbolMarginExchangeRate,
					symbolProfitExchangeRate
				);

				// 保存持久化交易数据
				BigDecimal tradeVolume = tradeService.saveTradeData(order, bagOrder, tradeRecordsUpdateList, symbolMarginExchangeRate, account, accountGroup);

				// A-Book 飞单对冲：先检查品种级别配置，再 fallback 到账户组
				SymbolsEntity symConf = symbolsService.getSymbol(order.getSymbol());
				BookType effectiveBookType = (symConf != null && symConf.getBookType() != null)
						? symConf.getBookType() : accountGroup.getBookType();
				String effectiveDatasource = (symConf != null && symConf.getHedgeDatasource() != null)
						? symConf.getHedgeDatasource() : accountGroup.getHedgeDatasource();
				if (BookType.A_BOOK.equals(effectiveBookType)
						&& effectiveDatasource != null
						&& order.getType() == OrderType.MARKET_ORDER) {
					try {
						order.setHedgeStatus(HedgeStatus.SENT);
						updateById(order);
						HedgeOrderVO hedgeVO = new HedgeOrderVO();
						hedgeVO.setDatasource(effectiveDatasource);
						hedgeVO.setOrderId(order.getId());
						hedgeVO.setSymbol(order.getSymbol());
						hedgeVO.setBuySell(order.getBuySell() != null ? order.getBuySell().name() : null);
						hedgeVO.setQty(order.getOrderVolume());
						hedgeVO.setPrice(order.getTradePrice());
						hedgeClient.submitHedge(hedgeVO);
					} catch (Exception e) {
						log.error("A-Book hedge submitHedge failed for orderId={}: {}", order.getId(), e.getMessage(), e);
					}
				}

				// 其他操作
				takeProfit = order.getTakeProfit();
				stopLoss = order.getStopLoss();
				// TODO 发送站内信
				sendMessageService.msgOrderTrade(bagOrder.getTradeAccountId(),account.getClientId(), order.getId(), tradeVolume, order.getSymbol(), order.getType(), order.getBuySell(),order.getTradePrice());
				// 异步同步 websocket 账户和订单变更信息
				accountService.accountWsSync(bagOrder.getTradeAccountId());
				tradeService.orderWsSync(account.getId(), WsOrderSyncType.MARKET_ORDER);
				if (order.getType() != OrderType.MARKET_ORDER) tradeService.orderWsSync(account.getId(), WsOrderSyncType.LIMIT_ORDER);
//				tradeService.tradeWsSync(account.getId(), tradeRecordsUpdateList);
				sendMessageService.tradeSuc(tradeRecordsCreateDTO,bagOrder);
			}
		}

		if (bagOrder != null) {
			// 创建修改止盈止损单 // 异步调用需要使用bean
			IOrdersService ordersService = SpringUtil.getBean(IOrdersService.class);
			ordersService.takeProfitOrStopLoss(bagOrder.getTradeAccountId(), account.getAccountGroupId(), bagOrder.getId(), bagOrder.getSymbol(),
				takeProfit, stopLoss, bagOrder.getOrderVolume(), bagOrder.getBuySell(), bagOrder.getStatus(), false);
		}
	}

	/**
	 * 创建修改止盈止损单 异步
	 * TODO 异步修改止盈止损单存在幂等性问题
	 * @param tradeAccountId
	 * @param accountGroupId
	 * @param bagOrderId
	 * @param symbol
	 * @param takeProfit
	 * @param stopLoss
	 * @param bagOrderVolume
	 * @param bagOrderDirection
	 * @param bagOrderStatus
	 * @param isEdit
	 * @return
	 */
	@Async
	@Override
	public void takeProfitOrStopLoss(Long tradeAccountId, Long accountGroupId, Long bagOrderId, String symbol,
										BigDecimal takeProfit, BigDecimal stopLoss, BigDecimal bagOrderVolume,
										TradeDirection bagOrderDirection, BagOrderStatus bagOrderStatus, Boolean isEdit) {
		if (bagOrderId != null) {
			// 创建止盈单，有则更新，无则新建
			QueryWrapper<OrdersEntity> queryWrapperTakeProfit = new QueryWrapper<>();
			queryWrapperTakeProfit.eq("trade_account_id", tradeAccountId);
			queryWrapperTakeProfit.eq("symbol", symbol);
			queryWrapperTakeProfit.like("bag_order_ids", bagOrderId);
			queryWrapperTakeProfit.eq("type", OrderType.TAKE_PROFIT_ORDER);
			queryWrapperTakeProfit.eq("status", OrderStatus.ENTRUST);
			OrdersEntity orderTakeProfit = super.getOne(queryWrapperTakeProfit);

			// 如果持仓单状态已完成或者持仓单买卖方向与止盈止损单一致，则取消止盈止损单
			if (orderTakeProfit != null && (bagOrderStatus == BagOrderStatus.FINISH || orderTakeProfit.getBuySell() == bagOrderDirection)) {
				// 删除止盈单
				Assert.isTrue(orderCancel(orderTakeProfit.getId(), OrderStatus.CANCEL, null, "持仓单已完成取消止盈单"), I18nUtil.language("core.take_profit_order_cancel_fail"));
				// 持仓单买卖方向与止盈止损单一致(说明买卖方向发送了改变)，创建新的止盈单
				if (orderTakeProfit.getBuySell() == bagOrderDirection && bagOrderVolume.compareTo(BigDecimal.ZERO) > 0 && takeProfit != null) {
					createTakeProfitOrder(tradeAccountId, bagOrderId, symbol, takeProfit, bagOrderVolume, bagOrderDirection);
				}
			} else if (bagOrderStatus == BagOrderStatus.BAG && bagOrderVolume.compareTo(BigDecimal.ZERO) > 0 ) {
				if (orderTakeProfit != null) {
					if (takeProfit != null) {
						// 修改订单
						OrderEditVO orderEditVO = new OrderEditVO();
						orderEditVO.setOrderId(orderTakeProfit.getId());
						orderEditVO.setLimitPrice(takeProfit);
						orderEditVO.setOrderVolume(bagOrderVolume);
						orderEditVO.setTakeProfit(null);
						orderEdit(orderEditVO, orderTakeProfit, accountGroupId);
					} else {
						if (isEdit) Assert.isTrue(orderCancel(orderTakeProfit.getId(), OrderStatus.CANCEL, null, "止盈设置空，取消止盈单"), I18nUtil.language("core.take_profit_order_cancel_fail"));// 删除止盈单
						else {
							orderTakeProfit.setOrderVolume(bagOrderVolume);
							super.saveOrUpdate(orderTakeProfit);
						}
					}
				} else if (takeProfit != null) {
					createTakeProfitOrder(tradeAccountId, bagOrderId, symbol, takeProfit, bagOrderVolume, bagOrderDirection);
				}
			}

			// 创建止损单，有则更新，无则新建
			QueryWrapper<OrdersEntity> queryWrapperStopLoss = new QueryWrapper<>();
			queryWrapperStopLoss.eq("trade_account_id", tradeAccountId);
			queryWrapperStopLoss.eq("symbol", symbol);
			queryWrapperStopLoss.like("bag_order_ids", bagOrderId);
			queryWrapperStopLoss.eq("type", OrderType.STOP_LOSS_ORDER);
			queryWrapperStopLoss.eq("status", OrderStatus.ENTRUST);
			OrdersEntity orderStopLoss = super.getOne(queryWrapperStopLoss);

			// 如果持仓单状态已完成或者持仓单买卖方向与止盈止损单一致，则取消止盈止损单
			if (orderStopLoss != null && (bagOrderStatus == BagOrderStatus.FINISH || orderStopLoss.getBuySell() == bagOrderDirection)) {
				// 删除止损单
				Assert.isTrue(orderCancel(orderStopLoss.getId(), OrderStatus.CANCEL, null, "持仓单已完成取消止损单"), I18nUtil.language("core.stop_loss_order_cancel_fail"));
				// 持仓单买卖方向与止盈止损单一致(说明买卖方向发送了改变)，创建新的止损单
				if (orderStopLoss.getBuySell() == bagOrderDirection && bagOrderVolume.compareTo(BigDecimal.ZERO) > 0 && stopLoss != null) {
					createStopLossOrder(tradeAccountId, bagOrderId, symbol, stopLoss, bagOrderVolume, bagOrderDirection);
				}
			} else if (bagOrderStatus == BagOrderStatus.BAG && bagOrderVolume.compareTo(BigDecimal.ZERO) > 0) {
				if (orderStopLoss != null) {
					if (stopLoss != null) {
						// 修改订单
						OrderEditVO orderEditVO = new OrderEditVO();
						orderEditVO.setOrderId(orderStopLoss.getId());
						orderEditVO.setLimitPrice(stopLoss);
						orderEditVO.setOrderVolume(bagOrderVolume);
						orderEditVO.setStopLoss(null);
						orderEdit(orderEditVO, orderStopLoss, accountGroupId);
					} else {
						if (isEdit) Assert.isTrue(orderCancel(orderStopLoss.getId(), OrderStatus.CANCEL, null, "设置止损为空，取消止损单"), I18nUtil.language("core.stop_loss_order_cancel_fail"));// 删除止损单
						else {
							orderStopLoss.setOrderVolume(bagOrderVolume);
							super.saveOrUpdate(orderStopLoss);
						}
					}
				} else if (stopLoss != null) {
					createStopLossOrder(tradeAccountId, bagOrderId, symbol, stopLoss, bagOrderVolume, bagOrderDirection);
				}
			}
		}
	}

	/**
	 * 创建新的止损单
	 * @param tradeAccountId
	 * @param bagOrderId
	 * @param symbol
	 * @param stopLoss
	 * @param bagOrderVolume
	 * @param bagOrderDirection
	 */
	private void createStopLossOrder(Long tradeAccountId, Long bagOrderId, String symbol, BigDecimal stopLoss, BigDecimal bagOrderVolume, TradeDirection bagOrderDirection) {
		OrderCreateVO stopLossOrder = new OrderCreateVO();
		stopLossOrder.setTradeAccountId(tradeAccountId);
		stopLossOrder.setExecuteOrderId(bagOrderId);
		stopLossOrder.setSymbol(symbol);
		stopLossOrder.setOrderVolume(bagOrderVolume); // 订单数量为持仓单数量
		stopLossOrder.setBuySell(bagOrderDirection == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY); // 与持仓单反方向订单
		stopLossOrder.setType(OrderType.STOP_LOSS_ORDER);
		stopLossOrder.setLimitPrice(stopLoss);
		stopLossOrder.setCreateReason(OrderCreateReason.STOP_LOSS);
		log.warn("创建止损单：{}", JSON.toJSONString(stopLossOrder));
		// TODO 采用消息队列
		try {
			OrdersServiceImpl ordersService = SpringUtil.getBean(OrdersServiceImpl.class);
			ordersService.limitOrderLock(stopLossOrder);
		} catch (Exception e) {
			log.error("创建止损单异常：", e);
		}
	}

	/**
	 * 创建新的止盈单
	 * @param tradeAccountId
	 * @param bagOrderId
	 * @param symbol
	 * @param takeProfit
	 * @param bagOrderVolume
	 * @param bagOrderDirection
	 */
	private void createTakeProfitOrder(Long tradeAccountId, Long bagOrderId, String symbol, BigDecimal takeProfit, BigDecimal bagOrderVolume, TradeDirection bagOrderDirection) {
		OrderCreateVO takeProfitOrder = new OrderCreateVO();
		takeProfitOrder.setTradeAccountId(tradeAccountId);
		takeProfitOrder.setExecuteOrderId(bagOrderId);
		takeProfitOrder.setSymbol(symbol);
		takeProfitOrder.setOrderVolume(bagOrderVolume);	// 订单数量为持仓单数量
		takeProfitOrder.setBuySell(bagOrderDirection == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);	// 与持仓单反方向订单
		takeProfitOrder.setType(OrderType.TAKE_PROFIT_ORDER);
		takeProfitOrder.setLimitPrice(takeProfit);
		takeProfitOrder.setCreateReason(OrderCreateReason.TAKE_PROFIT);
		log.warn("创建止盈单：{}", JSON.toJSONString(takeProfitOrder));
		// TODO 采用消息队列
		try {
			OrdersServiceImpl ordersService = SpringUtil.getBean(OrdersServiceImpl.class);
			ordersService.limitOrderLock(takeProfitOrder);
		} catch (Exception e) {
			log.error("创建止盈单异常：", e);
		}
	}

	/**
	 * 委托单 列表
	 * @param page
	 * @param ordersSearch
	 * @return
	 */
	@Override
	public IPage<OrdersPageVO> selectOrdersPage(IPage<OrdersPageVO> page, OrdersSearchVO ordersSearch) {
		// 客户查询时，加入可用历史查询条件
		Date usableTime = null;
		String[] userRole = AuthUtil.getUserRole().split(",");
		List<String> userRoleList = Arrays.asList(userRole);
		if (!OrderStatus.ENTRUST.getCode().equals(ordersSearch.getStatus())) {
			if (userRoleList.contains("client")) {
				Assert.notNull(ordersSearch.getAccountId(), I18nUtil.language("param.not_null", "accountId"));
				AccountEntity account = accountService.getAccount(Long.valueOf(ordersSearch.getAccountId()));
				Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));
				AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
				Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
				if (accountGroup.getUsableHistory() != null && accountGroup.getUsableHistory() > 0) {
					Date nowDate = new Date();
					usableTime = DateUtil.minusMonths(nowDate, accountGroup.getUsableHistory());
				}
			}
		}
		return page.setRecords(baseMapper.selectOrdersPage(page, ordersSearch,
			userRoleList.contains("ordinary") || userRoleList.contains("client") ? AuthUtil.getUserId() : null, usableTime));
	}

	/**
	 * 取消委托单
	 * @param id
	 * @param tradeAccountId
	 * @param orderStatus
	 * @param expirationTime
	 * @param remark
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public Boolean orderCancelLock(Long id, Long tradeAccountId, OrderStatus orderStatus, Date expirationTime, String remark) {
		return orderCancel(id, orderStatus, expirationTime, remark);
	}

	/**
	 * 取消委托单
	 * @param id
	 * @param orderStatus
	 * @param expirationTime
	 * @param remark
	 * @return
	 */
	private Boolean orderCancel(Long id, OrderStatus orderStatus, Date expirationTime, String remark) {
		// 修改订单
		OrdersEntity order = super.getById(id);
		Assert.notNull(order, I18nUtil.language("validate.not_null", "order"));
		Assert.isTrue(order.getStatus() == OrderStatus.ENTRUST, I18nUtil.language("core.order_not_support_cancel"));
		if (expirationTime != null) order.setExpirationTime(expirationTime);
		order.setStatus(orderStatus);
		order.setRemark(remark);
		// 订单完成时统计和通知
		tradeService.orderFinishUpdate(order, null);
		Assert.isTrue(super.saveOrUpdate(order), I18nUtil.language("return.save_fail"));
		log.warn("【{}】取消委托单: {}", order.getType(), order.inputLog());

		// 查询交易账户
		AccountEntity account = accountService.getAccount(order.getTradeAccountId());
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));

		// 清除 Redis
		redisService.deleteLimitOrder(order, account.getAccountGroupId());
		// 异步发送 websocket 限价订单变更信息
		tradeService.orderWsSync(account.getId(), WsOrderSyncType.LIMIT_ORDER);
		return true;
	}

	/**
	 * 委托订单修改
	 * @param orderEdit
	 * @param tradeAccountId
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public Boolean orderEditLock(OrderEditVO orderEdit, Long tradeAccountId) {
		// 查询订单
		OrdersEntity ordersEntity = super.getById(orderEdit.getOrderId());
		Assert.notNull(ordersEntity, I18nUtil.language("validate.not_null", "order"));
		Assert.isTrue(ordersEntity.getStatus() == OrderStatus.ENTRUST, I18nUtil.language("core.order_finish_not_update"));
		// 查询交易品种
		SymbolsEntity symbol = symbolsService.getSymbol(ordersEntity.getSymbol());
		Assert.notNull(symbol, I18nUtil.language("validate.not_null", "symbol"));
		// 查询交易账户
		AccountEntity account = accountService.getAccount(ordersEntity.getTradeAccountId());
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));

		// 查询验证交易账号是否可以交易该品种
		SymbolConfEntity symbolConfNew = accountGroupService.getSymbolConf(account.getAccountGroupId(), ordersEntity.getSymbol());
		Assert.notNull(symbolConfNew, I18nUtil.language("core.account_group_cannot_trade_symbol"));
		// 判断交易许可是否禁用
		Assert.isTrue(symbolConfNew.getTradeLicense() != TradeLicense.DISABLED, I18nUtil.language("core.symbol_prohibit_trade"));
		// 验证订单类型与配置限制订单类型
		List<String> orderTypeList = tradeValidateService.validateStopLimit(symbolConfNew.getOrderType(), orderEdit.getStopLoss(), orderEdit.getTakeProfit());

		if (ordersEntity.getType() != OrderType.STOP_LOSS_ORDER && ordersEntity.getType() != OrderType.TAKE_PROFIT_ORDER) {
			// 限价和停损级别校验
			JSONObject priceJson = redisService.getPriceJson(ordersEntity.getSymbol() + "-" + account.getAccountGroupId());
			BigDecimal contrastPrice = ordersEntity.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("sell") : priceJson.getBigDecimal("buy");
			BigDecimal limitStopLevel = new BigDecimal(symbolConfNew.getLimitStopLevel()).multiply(new BigDecimal("0.1").pow(symbol.getSymbolDecimal()));
			BigDecimal limitContrastPrice = tradeValidateService.limitValidate(ordersEntity.getType(), orderEdit.getLimitPrice(), contrastPrice, limitStopLevel, symbol.getSymbolDecimal());
			// 止盈止损，买单取买价，卖单取卖价，不需要取反
			if (limitContrastPrice.compareTo(BigDecimal.ZERO) == 0)
				limitContrastPrice = ordersEntity.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("buy") : priceJson.getBigDecimal("sell");
			tradeValidateService.stopValidate(ordersEntity.getBuySell(), orderEdit.getStopLoss(), orderEdit.getTakeProfit(), limitContrastPrice, limitStopLevel);
		}
		return orderEdit(orderEdit, ordersEntity, account.getAccountGroupId());
	}

	/**
	 * 委托订单修改
	 * @param orderEdit
	 * @param ordersEntity
	 * @param accountGroupId
	 * @return
	 */
	private Boolean orderEdit(OrderEditVO orderEdit, OrdersEntity ordersEntity, Long accountGroupId) {
		// 修改持仓单止盈止损，更新和数据库
		if (ordersEntity == null) ordersEntity = super.getById(orderEdit.getOrderId());
		ordersEntity.setLimitPrice(orderEdit.getLimitPrice());
		ordersEntity.setTakeProfit(orderEdit.getTakeProfit());
		ordersEntity.setStopLoss(orderEdit.getStopLoss());
		ordersEntity.setOrderVolume(orderEdit.getOrderVolume());
		Assert.isTrue(super.updateById(ordersEntity), I18nUtil.language("return.save_fail"));

		// 修改止盈单，止损单，更新redis
		Boolean updateBl = redisService.addLimitOrder(ordersEntity, accountGroupId);
		log.warn("【{}】修改委托单: {}", ordersEntity.getType(), ordersEntity.inputLog());
		Assert.isTrue(updateBl, I18nUtil.language("return.update_fail"));

		// 异步发送 websocket 限价订单变更信息
		tradeService.orderWsSync(ordersEntity.getTradeAccountId(), WsOrderSyncType.LIMIT_ORDER);
		return true;
	}

	/**
	 * 修改持仓单止盈止损
	 * @param stopProfitLossVO
	 * @param tradeAccountId
	 * @return
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public Boolean editStopProfitLossLock(StopProfitLossVO stopProfitLossVO, Long tradeAccountId) {
		// 查询持仓单
		BagOrderEntity bagOrder = bagOrderService.getById(stopProfitLossVO.getBagOrderId());
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		Assert.isTrue(bagOrder.getStatus() == BagOrderStatus.BAG, I18nUtil.language("core.order_finish_not_update"));
		// 查询交易品种
		SymbolsEntity symbol = symbolsService.getSymbol(bagOrder.getSymbol());
		Assert.notNull(symbol, I18nUtil.language("validate.not_null", "symbols"));
		// 查询交易账户
		AccountEntity account = accountService.getAccount(bagOrder.getTradeAccountId());
		Assert.notNull(account, I18nUtil.language("validate.not_null", "account"));

		// 查询验证交易账号是否可以交易该品种
		SymbolConfEntity symbolConfNew = accountGroupService.getSymbolConf(account.getAccountGroupId(), bagOrder.getSymbol());
		Assert.notNull(symbolConfNew, I18nUtil.language("core.account_group_cannot_trade_symbol"));
		// 判断交易许可是否禁用
		Assert.isTrue(symbolConfNew.getTradeLicense() != TradeLicense.DISABLED, I18nUtil.language("core.symbol_prohibit_trade"));
		// 验证订单类型与配置限制订单类型
		List<String> orderTypeList = tradeValidateService.validateStopLimit(symbolConfNew.getOrderType(), stopProfitLossVO.getStopLoss(), stopProfitLossVO.getTakeProfit());

		// 限价和停损级别校验
		JSONObject priceJson = redisService.getPriceJson(bagOrder.getSymbol() + "-" + account.getAccountGroupId());
		// 止盈止损，买单取买价，卖单取卖价，不需要取反
		BigDecimal contrastPrice = bagOrder.getBuySell() == TradeDirection.BUY ? priceJson.getBigDecimal("buy") : priceJson.getBigDecimal("sell");
		BigDecimal limitStopLevel = new BigDecimal(symbolConfNew.getLimitStopLevel()).multiply(new BigDecimal("0.1").pow(symbol.getSymbolDecimal()));
		tradeValidateService.stopValidate(bagOrder.getBuySell(), stopProfitLossVO.getStopLoss(), stopProfitLossVO.getTakeProfit(), contrastPrice, limitStopLevel);

		// 更新数据库
		bagOrder.setTakeProfit(stopProfitLossVO.getTakeProfit());
		bagOrder.setStopLoss(stopProfitLossVO.getStopLoss());
		Assert.isTrue(bagOrderService.saveOrUpdate(bagOrder), I18nUtil.language("return.save_fail"));
		// 更新redis
		redisService.updateBagOrder(bagOrder);
		log.warn("修改持仓单止盈止损：{}", bagOrder.inputLog());

		// 查询持仓单是否有止盈止损信息，有则修改，无则新建
		IOrdersService ordersService = SpringUtil.getBean(IOrdersService.class);
		ordersService.takeProfitOrStopLoss(bagOrder.getTradeAccountId(), account.getAccountGroupId(), bagOrder.getId(), bagOrder.getSymbol(),
			stopProfitLossVO.getTakeProfit(), stopProfitLossVO.getStopLoss(),
			bagOrder.getOrderVolume(), bagOrder.getBuySell(), bagOrder.getStatus(), true);

		return true;
	}

	/**
	 * 更新Redis委托单数据
	 * @param orderId
	 * @param tradeAccountId
	 */
	@Override
	@RedisLock(value = RedisLockConstant.LOCK_CORE_TRADE_ACCOUNT, type = LockType.FAIR, param = "#tradeAccountId") // TODO RedisLock 账户公平锁
	public void updateRedisOrder(Long orderId, Long tradeAccountId) {
		OrdersEntity orders = super.getById(orderId);
		if (orders != null) redisService.addLimitOrder(orders, StaticCache.accountGroupIdMap.get(orders.getTradeAccountId()));
	}

}
