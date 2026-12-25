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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.common.utils.OrderByUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.*;
import org.trade.core.enums.*;
import org.trade.core.job.CollectMonthTradeAmountCron;
import org.trade.core.service.*;
import org.trade.core.serviceUtils.ICommonService;
import org.trade.core.serviceUtils.IProfitService;
import org.trade.core.vo.AccountHighVO;
import org.trade.core.vo.OrderHighVO;
import org.trade.core.vo.detail.BagOrderDetailVO;
import org.trade.core.vo.detail.OrdersDetailVO;
import org.trade.core.vo.page.AccountPageVO;
import org.trade.core.vo.page.BagOrderPageVO;
import org.trade.core.vo.page.OrdersPageVO;
import org.trade.core.vo.page.TradeRecordsPageVO;
import org.trade.core.vo.save.*;
import org.trade.core.vo.search.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("coreApi/orders")
@Tag(name = "订单接口")
public class OrdersApiController extends BladeController {

	private final IBagOrderService bagOrderService;
	private final IOrdersService ordersService;
	private final ITradeRecordsService tradeRecordsService;
	private final ICommonService commonService;
	private final IAccountService accountService;
	private final ISymbolsService symbolsService;
	private final IProfitService profitService;

	@Value("${vts.license.enabled:false}")
	private boolean licenseEnabled;

	@Value("${vts.license.trade-time-limit:}")
	private String licenseTradeTimeLimit;

	@Value("${vts.license.trade-amount-limit:}")
	private String licenseTradeAmountLimit;

	@Value("${vts.follow.enabled:false}")
	private boolean followEnabled;

	/**
	 * 委托订单 详情
	 */
	@GetMapping("/orderDetail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:orders:orderDetail')")
	@Operation(summary = "委托订单-详情", description = "传入订单ID")
	public R<OrdersDetailVO> orderDetail(@Parameter(description = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		OrdersEntity detail = ordersService.getById(id);
		Assert.notNull(detail, I18nUtil.language("validate.not_null", "orders"));
		Assert.isTrue(commonService.operateAccountAuth(detail.getTradeAccountId()), I18nUtil.language("validate.no_data_permission"));

		OrdersDetailVO ordersDetail = new OrdersDetailVO();
		BeanUtils.copyProperties(detail, ordersDetail);
		// 查询用户信息
		AccountPageVO accountDetail = accountService.getAccountDetail(detail.getTradeAccountId());
		ordersDetail.setAccountDetail(accountDetail);

		return R.data(ordersDetail);
	}

	/**
	 * 委托订单 分页
	 */
	@GetMapping("/orderPage")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "委托订单-分页", description = "传入orders")
	public R<IPage<OrdersPageVO>> page(@Valid OrdersSearchVO ordersSearch, Query query) {
		if (ordersSearch.getStatus() != null) {
			String[] status = ordersSearch.getStatus().split(",");
			String[] statusCode = new String[status.length];
			for (int i = 0; i < status.length; i ++) {
				statusCode[i] = OrderStatus.valueOf(status[i]).getCode();
			}
			ordersSearch.setStatus(String.join(",", statusCode));
		}
		if (ordersSearch.getType() != null) {
			String[] type = ordersSearch.getType().split(",");
			String[] typeCode = new String[type.length];
			for (int i = 0; i < type.length; i ++) {
				typeCode[i] = OrderType.valueOf(type[i]).getCode();
			}
			ordersSearch.setType(String.join(",", typeCode));
		}
		// 验证&转换字段
		if (ordersSearch.getOrderByField() != null && !ordersSearch.getOrderByField().trim().equals("")) {
			String sqlField = OrderByUtil.verifyField(OrdersEntity.class, ordersSearch.getOrderByField());
			Assert.notNull(sqlField, I18nUtil.language("validate.not_null", "sqlField"));
			ordersSearch.setOrderByField(sqlField);
		}

		IPage<OrdersPageVO> pages = ordersService.selectOrdersPage(Condition.getPage(query), ordersSearch);
		return R.data(pages);
	}

	/**
	 * 委托订单-下单
	 */
	@ApiLog(value = "委托订单-下单")
	@PostMapping("/createOrder")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:orders:createOrder')")
	@Operation(summary = "委托订单-下单", description = "传入orders")
	public R<OrdersEntity> createOrder(@Valid @RequestBody OrderCreateVO orderCreate) {
		if (licenseEnabled && orderCreate.getExecuteOrderId() == null) {
			CollectMonthTradeAmountCron.verifyTradeLicense(licenseTradeTimeLimit, licenseTradeAmountLimit);
		}

		if (orderCreate.getStopLoss()!=null && BigDecimal.ZERO.compareTo(orderCreate.getStopLoss()) == 0) orderCreate.setStopLoss(null);
		if (orderCreate.getTakeProfit()!=null && BigDecimal.ZERO.compareTo(orderCreate.getTakeProfit()) == 0) orderCreate.setTakeProfit(null);

		// 跟单状态下，用户不可以进行下单操作（受 vts.follow.enabled 开关控制，默认关闭）
		AccountEntity account = accountService.getAccount(orderCreate.getTradeAccountId());
		if (followEnabled) {
			Assert.isTrue(account != null && account.getStatus() != AccountStatus.FOLLOW,
				I18nUtil.language("core.follow_account_not_create_order"));
		}

		Assert.isTrue(commonService.operateAccountAuth(account), I18nUtil.language("validate.no_data_permission"));
		OrdersEntity order = orderCreate.getType() == OrderType.MARKET_ORDER ? ordersService.marketOrderLock(orderCreate) : ordersService.limitOrderLock(orderCreate);

		return R.data(order);
	}

	/**
	 * 委托订单-修改
	 */
	@ApiLog(value = "委托订单-修改")
	@PostMapping("/orderEdit")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('core:orders:orderEdit')")
	@Operation(summary = "委托订单-修改", description = "传入orders")
	public R orderEdit(@Valid @RequestBody OrderEditVO orderEdit) {
		if (orderEdit.getStopLoss()!=null && BigDecimal.ZERO.compareTo(orderEdit.getStopLoss()) == 0) orderEdit.setStopLoss(null);
		if (orderEdit.getTakeProfit()!=null && BigDecimal.ZERO.compareTo(orderEdit.getTakeProfit()) == 0) orderEdit.setTakeProfit(null);

		OrdersEntity ordersEntity = ordersService.getById(orderEdit.getOrderId());
		Assert.notNull(ordersEntity, I18nUtil.language("validate.not_null", "orders"));
		Assert.isTrue(ordersEntity.getStatus() == OrderStatus.ENTRUST &&
				(ordersEntity.getType() != OrderType.MARKET_ORDER || ordersEntity.getType() != OrderType.STOP_LOSS_ORDER
					|| ordersEntity.getType() != OrderType.TAKE_PROFIT_ORDER ),
			I18nUtil.language("core.only_update_entrust_limit_order"));
		return R.status(ordersService.orderEditLock(orderEdit, ordersEntity.getTradeAccountId()));
	}

	/**
	 * 委托订单-取消
	 */
	@ApiLog(value = "委托订单-取消")
	@PostMapping("/orderCancel")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('core:orders:orderCancel')")
	@Operation(summary = "委托订单-取消", description = "传入orders")
	public R orderCancel(@Parameter(description = "订单id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		OrdersEntity order = ordersService.getById(id);
		Assert.notNull(order, I18nUtil.language("validate.not_null", "order"));
		Assert.isTrue(Boolean.TRUE.equals(commonService.operateAccountAuth(order.getTradeAccountId())), I18nUtil.language("validate.no_data_permission"));
		return R.status(ordersService.orderCancelLock(id, order.getTradeAccountId(), OrderStatus.CANCEL, null, "手动取消"));
	}

	/**
	 * 委托订单-计算新订单保证金
	 */
	@PostMapping("/newOrderMargin")
	@ApiOperationSupport(order = 60)
	@PreAuth("hasPermission('core:orders:newOrderMargin')")
	@Operation(summary = "委托订单-计算新订单保证金", description = "传入")
	public R<String> newOrderMargin(@Valid @RequestBody OrderCreateVO orderCreate) {
		BigDecimal newOrderMargin = ordersService.newOrderMargin(orderCreate);
		return R.data(newOrderMargin==null ? null : newOrderMargin.stripTrailingZeros().toPlainString());
	}

	/**
	 * 持仓订单 全部详情
	 */
	@GetMapping("/allDetail")
	@ApiOperationSupport(order = 70)
	@PreAuth("hasPermission('core:orders:allDetail')")
	@Operation(summary = "持仓订单-全部详情", description = "传入持仓单ID")
	public R<BagOrderDetailVO> allDetail(@Parameter(description = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		BagOrderDetailVO detail = ordersService.allDetail(id);
		Assert.isTrue(commonService.operateAccountAuth(detail.getTradeAccountId()), I18nUtil.language("validate.no_data_permission"));
		return R.data(detail);
	}

	/**
	 * 持仓订单 分页
	 */
	@GetMapping("/bgaOrderPage")
	@ApiOperationSupport(order = 80)
	@PreAuth("hasPermission('core:orders:bgaOrderPage')")
	@Operation(summary = "持仓订单-分页", description = "传入bagOrder")
	public R<IPage<BagOrderPageVO>> page(@Valid BagOrderSearchVO bagOrderSearch, Query query) {
		// 验证&转换字段
		if (bagOrderSearch.getOrderByField() != null && !bagOrderSearch.getOrderByField().trim().equals("")) {
			String sqlField = OrderByUtil.verifyField(BagOrderEntity.class, bagOrderSearch.getOrderByField());
			Assert.notNull(sqlField, I18nUtil.language("validate.not_null", "sqlField"));
			bagOrderSearch.setOrderByField(sqlField);
		}
		IPage<BagOrderPageVO> pages = bagOrderService.selectBagOrderPage(Condition.getPage(query), bagOrderSearch);
		return R.data(pages);
	}

	/**
	 * 持仓订单 报价&盈亏
	 */
	@GetMapping("/bgaOrderPriceProfit")
	@ApiOperationSupport(order = 81)
//	@PreAuth("hasPermission('core:orders:bgaOrderPriceProfit')")
	@Operation(summary = "持仓订单-报价&盈亏", description = "传入bagOrder")
	public R<JSONObject> bgaOrderPriceProfit(@Parameter(description = "交易账户ID-交易品种-账户组ID-持仓单ID（多个用','隔开）", required = true)
												 @RequestParam(name = "asgoArrayStr",required = true) String asgoArrayStr) {
		JSONObject bgaOrderPriceProfit = profitService.bgaOrderPriceProfit(asgoArrayStr);
		return R.data(bgaOrderPriceProfit);
	}

	/**
	 * 【全仓】追加预付款账户【敏感账户】
	 */
	@GetMapping("/crossHigh")
	@ApiOperationSupport(order = 90)
	@PreAuth("hasPermission('core:orders:crossHigh')")
	@Operation(summary = "【全仓】追加预付款账户【敏感账户】", description = "传入")
	public R<List<AccountHighVO>> crossHigh() {
		return R.data(bagOrderService.crossHighAccount());
	}

	/**
	 * 【逐仓】追加预付款订单【敏感订单】
	 */
	@GetMapping("/isolatedHigh")
	@ApiOperationSupport(order = 100)
	@PreAuth("hasPermission('core:orders:isolatedHigh')")
	@Operation(summary = "【逐仓】追加预付款订单【敏感订单】", description = "传入")
	public R<List<OrderHighVO>> isolatedHigh() {
		return R.data(bagOrderService.isolatedHighAccountOrder());
	}


	/**
	 * 持仓订单-追加逐仓保证金
	 */
	@ApiLog(value = "持仓订单-追加逐仓保证金")
	@PostMapping("/addMargin")
	@ApiOperationSupport(order = 110)
	@PreAuth("hasPermission('core:orders:addMargin')")
	@Operation(summary = "持仓订单-追加逐仓保证金", description = "传入orders")
	public R addMargin(@Valid @RequestBody OrderAddMarginSubmitVO orderAddMargin) {
		BagOrderEntity bagOrder = validateSubmit(orderAddMargin.getBagOrderId());
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		return R.status(bagOrderService.addMarginLock(bagOrder.getId(), bagOrder.getTradeAccountId(), orderAddMargin.getAddMargin()));
	}

	/**
	 * 持仓订单-提取逐仓保证金
	 */
	@ApiLog(value = "持仓订单-提取逐仓保证金")
	@PostMapping("/extractMargin")
	@ApiOperationSupport(order = 120)
	@PreAuth("hasPermission('core:orders:extractMargin')")
	@Operation(summary = "持仓订单-提取逐仓保证金", description = "传入orders")
	public R extractMargin(@Valid @RequestBody OrderExtractMarginSubmitVO orderExtractMargin) {
		BagOrderEntity bagOrder = validateSubmit(orderExtractMargin.getBagOrderId());
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		return R.status(bagOrderService.extractMarginLock(bagOrder.getId(), bagOrder.getTradeAccountId(), orderExtractMargin.getExtractMargin()));
	}

	/**
	 * 持仓订单-修改止盈止损
	 */
	@ApiLog(value = "持仓订单-修改止盈止损")
	@PostMapping("/stopProfitLoss")
	@ApiOperationSupport(order = 130)
	@PreAuth("hasPermission('core:orders:stopProfitLoss')")
	@Operation(summary = "持仓订单-修改止盈止损", description = "传入orders")
	public R stopProfitLoss(@Valid @RequestBody StopProfitLossVO stopProfitLossVO) {
		if (stopProfitLossVO.getStopLoss()!=null && BigDecimal.ZERO.compareTo(stopProfitLossVO.getStopLoss()) == 0) stopProfitLossVO.setStopLoss(null);
		if (stopProfitLossVO.getTakeProfit()!=null && BigDecimal.ZERO.compareTo(stopProfitLossVO.getTakeProfit()) == 0) stopProfitLossVO.setTakeProfit(null);

		BagOrderEntity bagOrder = bagOrderService.getById(stopProfitLossVO.getBagOrderId());
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		return R.status(ordersService.editStopProfitLossLock(stopProfitLossVO, bagOrder.getTradeAccountId()));
	}

	/**
	 * 成交记录 分页
	 */
	@GetMapping("/tradeRecordsPage")
	@ApiOperationSupport(order = 140)
	@PreAuth("hasPermission('core:orders:tradeRecordsPage')")
	@Operation(summary = "成交记录-分页", description = "传入tradeRecords")
	public R<IPage<TradeRecordsPageVO>> page(@Valid TradeRecordsSearchVO tradeRecordsSearch, Query query) {
		// 验证&转换字段
		if (tradeRecordsSearch.getOrderByField() != null && !tradeRecordsSearch.getOrderByField().trim().equals("")) {
			String sqlField = OrderByUtil.verifyField(TradeRecordsEntity.class, tradeRecordsSearch.getOrderByField());
			Assert.notNull(sqlField, I18nUtil.language("validate.not_null", "sqlField"));
			tradeRecordsSearch.setOrderByField(sqlField);
		}

		IPage<TradeRecordsPageVO> pages = tradeRecordsService.selectTradeRecordsPage(Condition.getPage(query), tradeRecordsSearch);
		return R.data(pages);
	}


	void setLicenseEnabled(boolean licenseEnabled) {
		this.licenseEnabled = licenseEnabled;
	}

	void setLicenseTradeTimeLimit(String licenseTradeTimeLimit) {
		this.licenseTradeTimeLimit = licenseTradeTimeLimit;
	}

	void setLicenseTradeAmountLimit(String licenseTradeAmountLimit) {
		this.licenseTradeAmountLimit = licenseTradeAmountLimit;
	}

	void setFollowEnabled(boolean followEnabled) {
		this.followEnabled = followEnabled;
	}

	/**
	 * 验证提交
	 * @param bagOrderId
	 * @return
	 */
	private BagOrderEntity validateSubmit(Long bagOrderId) {
		BagOrderEntity bagOrder = bagOrderService.getById(bagOrderId);
		Assert.notNull(bagOrder, I18nUtil.language("validate.not_null", "bagOrder"));
		Assert.isTrue(commonService.operateAccountAuth(bagOrder.getTradeAccountId()), I18nUtil.language("validate.no_data_permission"));
		// 判断订单保证金类型是否是逐仓
		Assert.isTrue(bagOrder.getMarginType() == MarginType.ISOLATED_MARGIN, I18nUtil.language("core.order_not_isolated"));
		Assert.isTrue(bagOrder.getStatus() == BagOrderStatus.BAG, I18nUtil.language("core.cannot_operate_finish_order"));
		return bagOrder;
	}
}
