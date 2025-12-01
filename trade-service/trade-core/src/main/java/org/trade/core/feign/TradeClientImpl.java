package org.trade.core.feign;

import com.alibaba.fastjson.JSON;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.service.*;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.serviceUtils.IMarginService;
import org.trade.core.serviceUtils.IRedisService;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.core.vo.save.OrderMarginCreateVO;
import org.trade.core.vo.save.OrderMarginToVolumeVO;
import org.trade.core.vo.save.OrderVolumeToMarginVO;
import org.trade.core.vo.search.AccountTradeSymbolListSearchVO;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

@RestController
@AllArgsConstructor
public class TradeClientImpl implements ITradeClient {

	@Autowired
	private IOrdersService ordersService;
	@Autowired
	private IMarginService marginService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private IAccountGroupService accountGroupService;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private ICacheService cacheService;

	/**
	 * 创建委托单
	 */
	@Override
	@PostMapping(API_PREFIX + "/createOrder")
	public R<OrdersEntity> createOrder(@Valid @RequestBody OrderCreateVO orderCreate) {
		if (orderCreate.getStopLoss()!=null && BigDecimal.ZERO.compareTo(orderCreate.getStopLoss()) == 0) orderCreate.setStopLoss(null);
		if (orderCreate.getTakeProfit()!=null && BigDecimal.ZERO.compareTo(orderCreate.getTakeProfit()) == 0) orderCreate.setTakeProfit(null);
		return R.data(orderCreate.getType() == OrderType.MARKET_ORDER ? ordersService.marketOrderLock(orderCreate) : ordersService.limitOrderLock(orderCreate));
	}

	/**
	 * 根据保证金创建委托单
	 * @param orderMarginCreateVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/marginCreateOrder")
	public R<OrdersEntity> marginCreateOrder(@Valid OrderMarginCreateVO orderMarginCreateVO) {
		OrderCreateVO orderCreate = new OrderCreateVO();
		BeanUtils.copyProperties(orderMarginCreateVO, orderCreate);
		BigDecimal orderVolume = getMarginToVolume(orderCreate.getSymbol(), orderCreate.getTradeAccountId(), orderCreate.getBuySell(),
			orderMarginCreateVO.getBaseMargin(), orderCreate.getLeverageMultiple());
		Assert.isTrue(orderVolume.compareTo(BigDecimal.ZERO) > 0, I18nUtil.language("core.margin_error"));
		orderCreate.setOrderVolume(orderVolume);

		if (orderCreate.getStopLoss()!=null && BigDecimal.ZERO.compareTo(orderCreate.getStopLoss()) == 0) orderCreate.setStopLoss(null);
		if (orderCreate.getTakeProfit()!=null && BigDecimal.ZERO.compareTo(orderCreate.getTakeProfit()) == 0) orderCreate.setTakeProfit(null);
		return R.data(orderCreate.getType() == OrderType.MARKET_ORDER ? ordersService.marketOrderLock(orderCreate) : ordersService.limitOrderLock(orderCreate));
	}

	/**
	 * 预估新订单保证金
	 */
	@Override
	@PostMapping(API_PREFIX + "/newOrderMargin")
	@ApiOperation(value = "计算新订单保证金", notes = "传入")
	public R<String> newOrderMargin(@Valid @RequestBody OrderCreateVO orderCreate) {
		BigDecimal newOrderMargin = ordersService.newOrderMargin(orderCreate);
		return R.data(newOrderMargin==null ? null : newOrderMargin.stripTrailingZeros().toPlainString());
	}

	/**
	 * 计算单笔订单基础保证金
	 * @param orderVolumeToMarginVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/orderBaseMargin")
	@ApiOperation(value = "计算单笔订单基础保证金", notes = "传入")
	public R<String> orderBaseMargin(@Valid @RequestBody OrderVolumeToMarginVO orderVolumeToMarginVO) {
		// 配置信息
		AccountEntity account = accountService.getAccount(orderVolumeToMarginVO.getTradeAccountId());
		SymbolConfEntity symbolConf = getSymbolConf(orderVolumeToMarginVO.getSymbol(), account.getAccountGroupId(), orderVolumeToMarginVO.getBuySell());
		// 开盘均价
		BigDecimal startAvgPrice = getMarketPrice(orderVolumeToMarginVO.getBuySell(), orderVolumeToMarginVO.getSymbol(), account.getAccountGroupId());

		BigDecimal baseMargin = marginService.computeOrderBaseMargin(orderVolumeToMarginVO.getOrderVolume(),
			orderVolumeToMarginVO.getLeverageMultiple(), symbolConf, startAvgPrice);
		return R.data(baseMargin==null ? null : baseMargin.stripTrailingZeros().toPlainString());
	}

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param orderMarginToVolumeVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/baseMarginComputeVolume")
	@ApiOperation(value = "根据订单基础保证金计算下单手数", notes = "传入")
	public R<String> baseMarginComputeVolume(@Valid @RequestBody OrderMarginToVolumeVO orderMarginToVolumeVO) {
		BigDecimal orderVolume = getMarginToVolume(orderMarginToVolumeVO.getSymbol(), orderMarginToVolumeVO.getTradeAccountId(), orderMarginToVolumeVO.getBuySell(),
												orderMarginToVolumeVO.getBaseMargin(), orderMarginToVolumeVO.getLeverageMultiple());
		return R.data(orderVolume==null ? null : orderVolume.stripTrailingZeros().toPlainString());
	}

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param symbol
	 * @param tradeAccountId
	 * @param buySell
	 * @param baseMargin
	 * @param leverageMultiple
	 * @return
	 */
	private BigDecimal getMarginToVolume(String symbol, Long tradeAccountId, TradeDirection buySell, BigDecimal baseMargin, Integer leverageMultiple) {
		// 配置信息
		AccountEntity account = accountService.getAccount(tradeAccountId);
		SymbolConfEntity symbolConf = getSymbolConf(symbol, account.getAccountGroupId(), buySell);
		String symbolConfStr = JSON.toJSONString(symbolConf);
		// 开盘均价
		BigDecimal startAvgPrice = getMarketPrice(buySell, symbol, account.getAccountGroupId());

		BigDecimal orderVolume = marginService.baseMarginComputeVolume(baseMargin, leverageMultiple, symbolConfStr, startAvgPrice);
		return orderVolume;
	}

	/**
	 * 获取品种配置
	 * @param symbol
	 * @param accountGroupId
	 * @param buySell
	 */
	private SymbolConfEntity getSymbolConf(String symbol, Long accountGroupId, TradeDirection buySell) {
		// 获取交易品种配置信息
		SymbolConfEntity accountGroupSymbolConf = accountGroupService.getSymbolConf(accountGroupId, symbol);
		Assert.notNull(accountGroupSymbolConf, I18nUtil.language("core.account_cannot_trade_symbol"));
		return accountGroupSymbolConf;
	}

	/**
	 * 获取品种价格
	 * @param buySell
	 * @param symbol
	 * @param accountGroupId
	 * @return
	 */
	private BigDecimal getMarketPrice(TradeDirection buySell, String symbol, Long accountGroupId) {
		return redisService.getPrice(symbol + "-" + accountGroupId, buySell);
	}
}
