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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.WebUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.MoneyRecordsEntity;
import org.trade.core.service.*;

import javax.validation.constraints.NotNull;

/**
 * 公开接口 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/public")
@Api(value = "公开接口", tags = "公开接口接口")
public class PublicApiController extends BladeController {

	private final IOrdersService ordersService;
	private final IBagOrderService bagOrderService;
	private final ISymbolsService symbolsService;
	private final IHolidayService holidayService;
	private final IMoneyRecordsService moneyRecordsService;
	private final BladeRedis bladeRedis;

	/**
	 * 判断品种是否是假期
	 */
	@GetMapping("/symbol/holiday")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "判断品种是否是假期", notes = "传入")
	public R<Boolean> holiday(@ApiParam(value = "symbol", required = true) @NotNull(message = "{param.not_null}") @RequestParam String symbol) {
		return R.data(holidayService.symbolIsHoliday(symbol));
	}

	/**
	 * 测试国际化
	 */
	@GetMapping("/test/i18n")
	@ApiOperationSupport(order = 30)
	@ApiOperation(value = "测试国际化", notes = "传入null")
	public R<String> i18n(@ApiParam(value = "key", required = true) @NotNull(message = "{param.not_null}") @RequestParam String key) {
		return R.data(I18nUtil.language(key));
	}

	/**
	 * 测试时间转换
	 */
	@GetMapping("/test/timeConvert")
	@ApiOperationSupport(order = 40)
	@ApiOperation(value = "测试时间转换", notes = "传入null")
	public R<MoneyRecordsEntity> timeConvert(@ApiParam(value = "moneyRecordsId", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long moneyRecordsId) {
		MoneyRecordsEntity moneyRecords = moneyRecordsService.getById(moneyRecordsId);
		return R.data(moneyRecords);
	}

	/**
	 * 测试缓存添加
	 */
//	@GetMapping("/test/cacheAdd")
//	@ApiOperationSupport(order = 50)
//	@ApiOperation(value = "测试缓存添加", notes = "传入null")
//	@Cacheable(cacheNames = "test:cache", key = "#key")
//	public R<String> cacheAdd(@ApiParam(value = "key", required = true) @NotNull(message = "{param.not_null}") @RequestParam String key) {
//		return R.data(key + System.currentTimeMillis());
//	}

	/**
	 * 测试缓存移除
	 */
//	@GetMapping("/test/cacheRemove")
//	@ApiOperationSupport(order = 60)
//	@ApiOperation(value = "测试缓存移除", notes = "传入null")
//	public R<String> cacheRemove(@ApiParam(value = "key", required = true) @NotNull(message = "{param.not_null}") @RequestParam String key) {
//		bladeRedis.del("test:cache" + "::" + key);
//		return R.success("移除成功！");
//	}

	/**
	 * 测试排序
	 */
	@GetMapping("/test/orderBy")
	@ApiOperationSupport(order = 70)
	@ApiOperation(value = "测试排序", notes = "传入null")
	public R<String> orderBy(@ApiParam(value = "field", required = true) @NotNull(message = "{param.not_null}") @RequestParam String field) {
		return R.data(OrderByUtil.verifyField(BagOrderEntity.class, field) + " " + OrderByUtil.OrderBy.DESC);
	}

	/**
	 * 测试获取IP
	 */
	@GetMapping("/test/getIp")
	@ApiOperationSupport(order = 80)
	@ApiOperation(value = "测试获取IP", notes = "传入null")
	public R<String> getIp() {
		return R.data(WebUtil.getIP());
	}

	/**
	 * 一键平仓
	 */
//	@GetMapping("/test/clearBagOrder")
//	@ApiOperationSupport(order = 90)
//	@ApiOperation(value = "测试获取IP", notes = "传入null")
//	public R clearBagOrder() {
//		QueryWrapper<BagOrderEntity> queryWrapper = new QueryWrapper<>();
//		queryWrapper.eq("status", BagOrderStatus.BAG.getCode());
//		List<BagOrderEntity> bagOrderList = bagOrderService.list(queryWrapper);
//		for (BagOrderEntity bagOrder : bagOrderList) {
//			try {
//				OrderCreateVO orderCreateVO = new OrderCreateVO();
//				orderCreateVO.setType(OrderType.MARKET_ORDER);
//				orderCreateVO.setExecuteOrderId(bagOrder.getId());
//				orderCreateVO.setOrderVolume(bagOrder.getOrderVolume());
//				orderCreateVO.setSymbol(bagOrder.getSymbol());
//				orderCreateVO.setBuySell(bagOrder.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);
//				orderCreateVO.setTradeAccountId(bagOrder.getTradeAccountId());
//				ordersService.createOrder(orderCreateVO);
//			} catch (Exception e) {
//				log.error("异常 Exception: ", e);
//			}
//		}
//		return R.success("平仓成功！");
//	}

	// -----------------------------------------------

//	@Autowired
//	private IMt5ApiService mt5ApiService;
//	/**
//	 * 交易账户组树
//	 */
//	@GetMapping("/test/groupTree")
//	@ApiOperationSupport(order = 201)
//	@ApiOperation(value = "交易账户组树", notes = "传入null")
//	public R<List<TreeNode>> groupTree() {
//		List<TreeNode> treeNodes = mt5ApiService.groupTree();
//		return R.data(treeNodes);
//	}
//	/**
//	 * 交易品种树
//	 */
//	@GetMapping("/test/symbolTree")
//	@ApiOperationSupport(order = 202)
//	@ApiOperation(value = "交易账户组树", notes = "传入null")
//	public R<TreeNode> symbolTree() {
//		TreeNode treeNode = mt5ApiService.symbolTree("real\\MCMarkets\\Retail\\USD\\Spread\\T0");
//		return R.data(treeNode);
//	}
//	/**
//	 * 交易账户列表
//	 */
//	@GetMapping("/test/tradeAccountList")
//	@ApiOperationSupport(order = 203)
//	@ApiOperation(value = "交易账户列表", notes = "传入null")
//	public R<List<String>> tradeAccountList() {
//		List<String> accountList = mt5ApiService.tradeAccountList();
//		return R.data(accountList);
//	}
//	/**
//	 * 查询交易账户(缓存中获取)
//	 */
//	@GetMapping("/test/getTradeAccount")
//	@ApiOperationSupport(order = 204)
//	@ApiOperation(value = "查询交易账户(缓存中获取)", notes = "传入null")
//	public R<TradeAccount> getTradeAccount() {
//		TradeAccount tradeAccount = mt5ApiService.getTradeAccount("1030");
//		return R.data(tradeAccount);
//	}
//	/**
//	 * 同步查询交易账户
//	 */
//	@GetMapping("/test/syncTradeAccount")
//	@ApiOperationSupport(order = 205)
//	@ApiOperation(value = "同步查询交易账户", notes = "传入null")
//	public R<TradeAccount> syncTradeAccount() {
//		TradeAccount tradeAccount = mt5ApiService.syncTradeAccount("1030");
//		return R.data(tradeAccount);
//	}
//	/**
//	 * 根据时间段查询交易记录
//	 */
//	@GetMapping("/test/tradeRecords")
//	@ApiOperationSupport(order = 206)
//	@ApiOperation(value = "根据时间段查询交易记录", notes = "传入null")
//	public R<List<TradeRecord>> tradeRecords() {
//		List<TradeRecord> tradeRecordList = mt5ApiService.tradeRecords("60316650", 1745840399L, 1745840399L);
//		return R.data(tradeRecordList);
//	}

}
