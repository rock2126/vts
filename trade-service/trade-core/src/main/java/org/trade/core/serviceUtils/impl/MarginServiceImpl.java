package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.I18nUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.TradeRecordsEntity;
import org.trade.core.enums.*;
import org.trade.core.mapper.BagOrderMapper;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.serviceUtils.IExchangeSettlementService;
import org.trade.core.serviceUtils.IMarginService;
import org.trade.core.service.ISymbolsService;
import org.trade.core.serviceUtils.IRedisService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/**
 * 保证金 服务实现类
 */
@Slf4j
@Service
public class MarginServiceImpl implements IMarginService {

	private static final String DEFAULT_CURRENCY = "USD";

	@Autowired
	private IRedisService redisService;
	@Autowired
	private ICacheService cacheService;
	@Autowired
	private BagOrderMapper bagOrderMapper;
	@Autowired
	private ISymbolsService symbolsService;
	@Autowired
	private IAccountGroupService accountGroupService;
	@Autowired
	private IExchangeSettlementService exchangeSettlementService;

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConfStr, startAvgPrice, null);
	}

	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConf, startAvgPrice, null);
	}

	/**
	 * 计算单笔订单基础保证金
	 * @param volume
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConfStr, startAvgPrice, symbolMarginExchangeRate, DEFAULT_CURRENCY);
	}

	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		SymbolConfEntity symbolConf = JSON.parseObject(symbolConfStr, SymbolConfEntity.class);
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConf, startAvgPrice, symbolMarginExchangeRate, accountCurrency);
	}

	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice, String symbolMarginExchangeRate) {
		return computeOrderBaseMargin(volume, leverageMultiple, symbolConf, startAvgPrice, symbolMarginExchangeRate, DEFAULT_CURRENCY);
	}

	@Override
	public BigDecimal computeOrderBaseMargin(BigDecimal volume, Integer leverageMultiple, SymbolConfEntity symbolConf, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		JSONObject marginConfJson = JSON.parseObject(symbolConf.getPrepaymentConf());
		BigDecimal baseMargin = BigDecimal.ZERO;
		JSONObject marginMode = marginConfJson.getJSONObject(marginConfJson.getString("mode"));
		if (marginConfJson.getString("mode").equals("fixed_margin")) {	// 固定保证金
			// 订单保证金 = 订单手数 * 初始保证金
			baseMargin = volume.multiply(marginMode.getBigDecimal("initial_margin"));
		} else if (marginConfJson.getString("mode").equals("fixed_leverage")){	// 固定杠杆
			baseMargin = fixedLeverageMargin(symbolConf.getContractSize(), symbolConf.getCalculationType(), volume, marginMode.getBigDecimal("leverage_multiple"), startAvgPrice);
		} else if (marginConfJson.getString("mode").equals("float_leverage")){	// 浮动杠杆
			Assert.isTrue(leverageMultiple!=null && leverageMultiple > 0, I18nUtil.language("core.float_lever_multiple_not_null"));
			// 固定杠杆和浮动杠杆计算方式一致
			baseMargin = fixedLeverageMargin(symbolConf.getContractSize(), symbolConf.getCalculationType(), volume, new BigDecimal(leverageMultiple), startAvgPrice);
		}
		// baseMargin 预付款货币 转换汇率 账户结算货币（默认 USD）
		String settlementCurrency = normalizeCurrency(accountCurrency);
		if (symbolConf.getPrepaymentCurrency() != null && !symbolConf.getPrepaymentCurrency().equalsIgnoreCase(settlementCurrency)) {
			baseMargin = exchangeSettlementService.exchangeSettlementUsd(symbolConf.getPrepaymentCurrency(), baseMargin, settlementCurrency, symbolMarginExchangeRate);
		}
		return baseMargin;
	}

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param baseMargin
	 * @param symbol
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	@Override
	public BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice) {
		return baseMarginComputeVolume(baseMargin, leverageMultiple, symbolConfStr, startAvgPrice, null, DEFAULT_CURRENCY);
	}

	/**
	 * 根据订单基础保证金计算下单手数
	 * @param baseMargin
	 * @param leverageMultiple
	 * @param symbolConfStr
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate) {
		return baseMarginComputeVolume(baseMargin, leverageMultiple, symbolConfStr, startAvgPrice, symbolMarginExchangeRate, DEFAULT_CURRENCY);
	}

	@Override
	public BigDecimal baseMarginComputeVolume(BigDecimal baseMargin, Integer leverageMultiple, String symbolConfStr, BigDecimal startAvgPrice, String symbolMarginExchangeRate, String accountCurrency) {
		BigDecimal computeVolume = BigDecimal.ZERO;
		SymbolConfEntity symbolConf = JSON.parseObject(symbolConfStr, SymbolConfEntity.class);

		// baseMargin 账户结算货币（默认 USD）转换汇率 预付款货币
		String settlementCurrency = normalizeCurrency(accountCurrency);
		if (symbolConf.getPrepaymentCurrency() != null && !symbolConf.getPrepaymentCurrency().equalsIgnoreCase(settlementCurrency)) {
			baseMargin = exchangeSettlementService.usdExchangeSettlement(settlementCurrency, baseMargin, symbolConf.getPrepaymentCurrency(), symbolMarginExchangeRate);
		}

		JSONObject marginConfJson = JSON.parseObject(symbolConf.getPrepaymentConf());
		JSONObject marginMode = marginConfJson.getJSONObject(marginConfJson.getString("mode"));
		if (marginConfJson.getString("mode").equals("fixed_margin")) {	// 固定保证金
			// 订单手数 = 订单保证金 / 初始保证金
			computeVolume = baseMargin.divide(marginMode.getBigDecimal("initial_margin"), 8, BigDecimal.ROUND_DOWN);
		} else if (marginConfJson.getString("mode").equals("fixed_leverage")){	// 固定杠杆
			if (symbolConf.getCalculationType() == SymbolCalculationType.FOREIGN_CURRENCY) {
				// 【外汇】订单手数 = （订单保证金 * 杠杆）/ 合约大小
				computeVolume = baseMargin.multiply(new BigDecimal(leverageMultiple)).divide(new BigDecimal(symbolConf.getContractSize()), 8, BigDecimal.ROUND_DOWN);
			} else {
				// 订单手数 = （订单保证金 * 杠杆）/ 合约大小 / 开仓均价
				computeVolume = baseMargin.multiply(new BigDecimal(leverageMultiple))
					.divide(new BigDecimal(symbolConf.getContractSize()), 8, BigDecimal.ROUND_DOWN)
					.divide(startAvgPrice, 8, BigDecimal.ROUND_DOWN);
			}
		} else if (marginConfJson.getString("mode").equals("float_leverage")){	// 浮动杠杆
			Assert.isTrue(leverageMultiple!=null && leverageMultiple > 0, I18nUtil.language("core.float_lever_multiple_not_null"));
			// 固定杠杆和浮动杠杆计算方式一致
			if (symbolConf.getCalculationType() == SymbolCalculationType.FOREIGN_CURRENCY) {
				// 【外汇】订单手数 = （订单保证金 * 杠杆）/ 合约大小
				computeVolume = baseMargin.multiply(new BigDecimal(leverageMultiple)).divide(new BigDecimal(symbolConf.getContractSize()), 8, BigDecimal.ROUND_DOWN);
			} else {
				// 订单手数 = （订单保证金 * 杠杆）/ 合约大小 / 开仓均价
				computeVolume = baseMargin.multiply(new BigDecimal(leverageMultiple))
					.divide(new BigDecimal(symbolConf.getContractSize()), 8, BigDecimal.ROUND_DOWN)
					.divide(startAvgPrice, 8, BigDecimal.ROUND_DOWN);
			}
		}

		// 按交易步长向下取整，再校验最大最小下单量
		BigDecimal tradeStep = symbolConf.getTradeStep();
		if (tradeStep != null && tradeStep.signum() > 0) {
			computeVolume = computeVolume.divide(tradeStep, 0, BigDecimal.ROUND_DOWN).multiply(tradeStep);
		}
		if (computeVolume.compareTo(symbolConf.getMaxTrade()) > 0 || computeVolume.compareTo(symbolConf.getMinTrade()) < 0) {
			computeVolume = BigDecimal.ZERO;
		}
		return computeVolume;
	}

	/**
	 * 统计账户逐仓保证金
	 * @param accountId
	 * @return
	 */
	@Override
	public BigDecimal accountIsolatedMargin(Long accountId) {
		return accountIsolatedMargin(accountId, new ArrayList<TradeRecordsEntity>(), null);
	}

	/**
	 * 统计账户逐仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @return
	 */
	@Override
	public BigDecimal accountIsolatedMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList) {
		return accountIsolatedMargin(accountId, tradeRecordList, null);
	}

	/**
	 * 统计账户逐仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal accountIsolatedMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList, String symbolMarginExchangeRate) {
		String accountCurrency = resolveAccountCurrency(accountId);
		List<TradeRecordsEntity> marginTradeRecordList = new ArrayList<>(tradeRecordList);
		// 查询账户所有逐仓持仓订单
		List<Object> bagOrders = redisService.getBagOrderIsolated(accountId);
		BigDecimal isolatedMarginAll = BigDecimal.ZERO;
		for (Object bagOrderObj : bagOrders) {
			BagOrderEntity bagOrder = (BagOrderEntity) bagOrderObj;
			// 缓存中已完成的持仓单删除
			if (bagOrder.getStatus() == BagOrderStatus.FINISH) {
				redisService.deleteBagOrder(bagOrder);
				continue;
			}

			// 加入新订单保证金计算
			BigDecimal inVolume = BigDecimal.ZERO;
			BigDecimal outVolume = BigDecimal.ZERO;
			BigDecimal startAvgPrice = bagOrder.getStartPrice();

			Iterator<TradeRecordsEntity> tradeRecordIterator = marginTradeRecordList.iterator();
			while (tradeRecordIterator.hasNext()) {
				TradeRecordsEntity tradeRecord = tradeRecordIterator.next();
				if (tradeRecord.getBagOrderId() != null && tradeRecord.getBagOrderId().equals(bagOrder.getId())) {
					bagOrder.setLeverageMultiple(tradeRecord.getLeverageMultiple()); // 以新的杠杆为主
					// 加入或减少订单手数
					if (tradeRecord.getInOut() == TradeType.IN) {
						// 开仓均价（持仓单开仓价格 * 持仓单手数 + 委托单开仓价格 * 委托单手数）/（持仓单手数 + 委托单手数）
						startAvgPrice = bagOrder.getStartPrice().multiply(bagOrder.getOrderVolume()).add(tradeRecord.getStartPrice().multiply(tradeRecord.getTradingVolume()))
							.divide(bagOrder.getOrderVolume().add(tradeRecord.getTradingVolume()), 8, BigDecimal.ROUND_DOWN);
						bagOrder.setStartPrice(startAvgPrice);
						// 加入新订单手数
						inVolume = inVolume.add(tradeRecord.getTradingVolume());
					} else if (tradeRecord.getInOut() == TradeType.OUT) {
						// OUT 减少平仓手数
						outVolume = outVolume.add(tradeRecord.getTradingVolume());
					}
					tradeRecordIterator.remove();
				}
			}
			// 重新计算订单保证金
			isolatedMarginAll = isolatedMarginAll.add(bagOrder.getOrderMargin());
			if (inVolume.compareTo(BigDecimal.ZERO) > 0) {
				BigDecimal orderMargin = computeOrderBaseMargin(inVolume, bagOrder.getLeverageMultiple(),
					bagOrder.getConf(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
				isolatedMarginAll = isolatedMarginAll.add(orderMargin);
			}
			if (outVolume.compareTo(BigDecimal.ZERO) > 0) {
				// 追加保证金后1手的平均保证金
				BigDecimal oneMargin = bagOrder.getOrderMargin().divide(bagOrder.getOrderVolume(), 8, BigDecimal.ROUND_DOWN);
				// 订单保证金 = 原订单保证金 -（平仓手数 * 追加保证金后1手的平均保证金）
				BigDecimal outMargin = outVolume.multiply(oneMargin);
				isolatedMarginAll = isolatedMarginAll.subtract(outMargin);
			}
		}
		// 加入新订单保证金计算
		for (TradeRecordsEntity tradeRecord : marginTradeRecordList) {
			// 追加新订单保证金
			BigDecimal orderMargin = computeOrderBaseMargin(tradeRecord.getTradingVolume(),
				tradeRecord.getLeverageMultiple(), tradeRecord.getRemark(), tradeRecord.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
			isolatedMarginAll = isolatedMarginAll.add(orderMargin);
		}
		return isolatedMarginAll;
	}

	/**
	 * 统计账户全仓保证金
	 * @param accountId
	 * @return
	 */
	@Override
	public BigDecimal accountCrossMargin(Long accountId) {
		return accountCrossMargin(accountId, new ArrayList<TradeRecordsEntity>(), null);
	}

	/**
	 * 统计账户全仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @return
	 */
	@Override
	public BigDecimal accountCrossMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList) {
		return accountCrossMargin(accountId, tradeRecordList, null);
	}

	/**
	 * 统计账户全仓保证金 + 新订单保证金
	 * @param accountId
	 * @param tradeRecordList
	 * @param symbolMarginExchangeRate 汇率
	 * @return
	 */
	@Override
	public BigDecimal accountCrossMargin(Long accountId, List<TradeRecordsEntity> tradeRecordList, String symbolMarginExchangeRate) {
		String accountCurrency = resolveAccountCurrency(accountId);
		List<TradeRecordsEntity> marginTradeRecordList = new ArrayList<>(tradeRecordList);
		// 查询账户所有全仓持仓订单
		List<Object> bagOrders = redisService.getBagOrderCross(accountId);
		// 收集保证金
		BigDecimal margin = BigDecimal.ZERO;
		// 统计账号每个产品交易手数
		JSONObject jsonSymbols = new JSONObject();
		// 1、遍历所有持仓单
		for (Object bagOrderObj : bagOrders) {
			BagOrderEntity bagOrder = (BagOrderEntity) bagOrderObj;
			// 缓存中已完成的持仓单删除
			if (bagOrder.getStatus() == BagOrderStatus.FINISH) {
				redisService.deleteBagOrder(bagOrder);
				continue;
			}

			// 在原有持仓订单中追加或减少手数保证金计算
			BigDecimal bagOrderVolumeOld = bagOrder.getOrderVolume();
			Integer leverageMultipleOld = bagOrder.getLeverageMultiple();
			TradeDirection tradeDirectionOld = bagOrder.getBuySell();
			BigDecimal inVolume = BigDecimal.ZERO;
			BigDecimal outVolume = BigDecimal.ZERO;

			Iterator<TradeRecordsEntity> tradeRecordIterator = marginTradeRecordList.iterator();
			while (tradeRecordIterator.hasNext()) {
				TradeRecordsEntity tradeRecord = tradeRecordIterator.next();
				if (tradeRecord.getBagOrderId() != null && tradeRecord.getBagOrderId().equals(bagOrder.getId())) {
					bagOrder.setLeverageMultiple(tradeRecord.getLeverageMultiple()); // 以新的杠杆为主
					// 加入或减少订单手数
					if (tradeRecord.getInOut() == TradeType.IN) {
						// IN 新增手数
						bagOrder.setOrderVolume(bagOrder.getOrderVolume().add(tradeRecord.getTradingVolume()));
						// 开仓均价（持仓单开仓价格 * 持仓单手数 + 委托单开仓价格 * 委托单手数）/（持仓单手数 + 委托单手数）
						BigDecimal startPrice = bagOrder.getStartPrice().multiply(bagOrder.getOrderVolume()).add(tradeRecord.getStartPrice().multiply(tradeRecord.getTradingVolume()))
							.divide(bagOrder.getOrderVolume().add(tradeRecord.getTradingVolume()), 8, BigDecimal.ROUND_DOWN);
						bagOrder.setStartPrice(startPrice);
						inVolume = inVolume.add(tradeRecord.getTradingVolume());
					} else if (tradeRecord.getInOut() == TradeType.OUT) {
						// OUT 减少手数
						bagOrder.setOrderVolume(bagOrder.getOrderVolume().subtract(tradeRecord.getTradingVolume()));
						outVolume = outVolume.add(tradeRecord.getTradingVolume());
					}
					tradeRecordIterator.remove();
				}
			}
			// 订单手数=out成交手数，并且in成交手数大于0时（in成交手数和out成交手数均不等于0）。交易方向方式改变
			if (inVolume.compareTo(BigDecimal.ZERO) > 0 && outVolume.compareTo(BigDecimal.ZERO) > 0 && bagOrderVolumeOld.compareTo(outVolume) == 0)
				bagOrder.setBuySell(bagOrder.getBuySell()==TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);

			// 是否加入或减少订单手数, 订单手数变化、交易方向变化、杠杆倍数变化重新计算保证金
			if (bagOrderVolumeOld.compareTo(bagOrder.getOrderVolume()) != 0 || leverageMultipleOld != bagOrder.getLeverageMultiple()
			 || tradeDirectionOld != bagOrder.getBuySell()) {
				BigDecimal baseMargin = computeOrderBaseMargin(bagOrder.getOrderVolume(),
					bagOrder.getLeverageMultiple(), bagOrder.getConf(), bagOrder.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
				bagOrder.setOrderBaseMargin(baseMargin);
			}
			// 获取订单预付款类型
			if (bagOrder.getMode() == OrderMode.NETTING) {    // 净额模式，统计基础保证金
				// 浮动杠杆单独计算保证金
				margin = margin.add(bagOrder.getOrderBaseMargin());
			} else {
				// 统计账户每个产品信息
				countVolume(jsonSymbols, bagOrder.getSymbol(), bagOrder.getBuySell(), bagOrder.getOrderVolume(), bagOrder.getOrderBaseMargin(), bagOrder.getLeverageMultiple(),
					bagOrder.getConf(), bagOrderVolumeOld.compareTo(bagOrder.getOrderVolume()) != 0 ? symbolMarginExchangeRate : null);
			}
		}

		// 2、加入全新订单保证金计算
		for (TradeRecordsEntity tradeRecord : marginTradeRecordList) {
			// 获取成交记录预付款类型
			BigDecimal baseMargin = computeOrderBaseMargin(tradeRecord.getTradingVolume(),
				tradeRecord.getLeverageMultiple(), tradeRecord.getRemark(), tradeRecord.getStartPrice(), symbolMarginExchangeRate, accountCurrency);
			if (tradeRecord.getMode() == OrderMode.NETTING) {
				// 净额模式，统计基础保证金
				margin = margin.add(baseMargin);
			} else {
				countVolume(jsonSymbols, tradeRecord.getSymbol(), tradeRecord.getBuySell(), tradeRecord.getTradingVolume(),
					baseMargin, tradeRecord.getLeverageMultiple(), tradeRecord.getRemark(), symbolMarginExchangeRate);
			}
		}

		// 3、统计账户每个产品保证金 (除去净额模式)
		for (String key : jsonSymbols.keySet()) {
			JSONObject symbolJson = jsonSymbols.getJSONObject(key);
			String symbolConfStr = symbolJson.getString("symbolConf");
			SymbolConfEntity symbolConf = JSON.parseObject(symbolConfStr, SymbolConfEntity.class);
			JSONObject marginConf = JSON.parseObject(symbolConf.getPrepaymentConf());
			if (marginConf.getString("mode").equals("fixed_margin")) {	// 固定保证金
				// 净额模式统计基础保证金，锁仓模式重新统计
				BigDecimal fixedMargin = fixedMargin(symbolJson.getBigDecimal("buyVolume"),
					symbolJson.getBigDecimal("sellVolume"), marginConf.getJSONObject(marginConf.getString("mode")));
				// fixedMargin 预付款货币 转换汇率 账户结算货币（默认 USD）
				if (symbolConf.getPrepaymentCurrency() != null && !symbolConf.getPrepaymentCurrency().equalsIgnoreCase(accountCurrency)) {
					fixedMargin = exchangeSettlementService.exchangeSettlementUsd(symbolConf.getPrepaymentCurrency(), fixedMargin, accountCurrency, symbolJson.getString("symbolMarginExchangeRate"));
				}
				margin = margin.add(fixedMargin);
			} else if (marginConf.getString("mode").equals("fixed_leverage") || marginConf.getString("mode").equals("float_leverage")){	// 固定杠杆、浮动杠杆
				BigDecimal symbolBuyMargin = symbolJson.getBigDecimal("buyMargin");
				BigDecimal symbolSellMargin = symbolJson.getBigDecimal("sellMargin");

				BigDecimal leverageMargin = BigDecimal.ZERO;
				// 收取单边最大
				JSONObject leverageJson = marginConf.getJSONObject(marginConf.getString("mode"));
				if (leverageJson.getBooleanValue("zero_hedged_margin"))
                    leverageMargin = uncoveredMargin(symbolJson.getBigDecimal("buyVolume"), symbolBuyMargin,
                        symbolJson.getBigDecimal("sellVolume"), symbolSellMargin);
                else if (leverageJson.containsKey("is_unilateral") && leverageJson.getBoolean("is_unilateral"))
					leverageMargin = symbolBuyMargin.compareTo(symbolSellMargin) >= 0 ? symbolBuyMargin : symbolSellMargin;
				else
					leverageMargin = symbolBuyMargin.add(symbolSellMargin);

				margin = margin.add(leverageMargin);
			}
		}
		return margin;
	}

    // 券商锁仓保证金为零时，仅对净敞口按较大一侧的每手平均保证金计提。
    static BigDecimal uncoveredMargin(BigDecimal buyVolume, BigDecimal buyMargin, BigDecimal sellVolume, BigDecimal sellMargin) {
        int side = buyVolume.compareTo(sellVolume);
        if (side == 0) return BigDecimal.ZERO;
        BigDecimal largerVolume = side > 0 ? buyVolume : sellVolume;
        BigDecimal largerMargin = side > 0 ? buyMargin : sellMargin;
        return largerMargin.multiply(buyVolume.subtract(sellVolume).abs()).divide(largerVolume, 8, RoundingMode.DOWN);
    }

	/**
	 * 【固定保证金】
	 * @param buyVolume
	 * @param sellVolume
	 * @param marginConf
	 * @return
	 */
	private BigDecimal fixedMargin(BigDecimal buyVolume, BigDecimal sellVolume, JSONObject marginConf) {
		BigDecimal symbolMargin = BigDecimal.ZERO;
		if (buyVolume.compareTo(sellVolume) > 0 ) {
			BigDecimal subtract = buyVolume.subtract(sellVolume);
			BigDecimal lockedPositionMargin = fixedMarginUnilateral(sellVolume, marginConf);
			BigDecimal initialMargin = marginConf.getBigDecimal("initial_margin").multiply(subtract);
			// 【买手数 > 卖手数】 = 卖手数 * 2 * 锁仓保证金 +（买手数 - 卖手数）* 初始保证金
			symbolMargin = lockedPositionMargin.add(initialMargin);
		} else if (buyVolume.compareTo(sellVolume) == 0) {
			// 【买手数 = 卖手数】 = 卖手数 * 2 * 锁仓保证金
			symbolMargin = fixedMarginUnilateral(sellVolume, marginConf);
		} else {
			BigDecimal subtract = sellVolume.subtract(buyVolume);
			BigDecimal lockedPositionMargin = fixedMarginUnilateral(buyVolume, marginConf);
			BigDecimal initialMargin = marginConf.getBigDecimal("initial_margin").multiply(subtract);
			// 【买手数 < 卖手数】 = 买手数 * 2 * 锁仓保证金 +（卖手数 - 买手数）* 初始保证金
			symbolMargin = lockedPositionMargin.add(initialMargin);
		}
		return symbolMargin;
	}

	/**
	 * 【固定保证金】 锁仓保证金 & 只收取单边最大
	 * @param lockedVolume
	 * @param marginConf
	 * @return
	 */
	private BigDecimal fixedMarginUnilateral(BigDecimal lockedVolume, JSONObject marginConf) {
		BigDecimal lockedPositionMargin;
		if (marginConf.getBoolean("is_unilateral"))	// 收单边最大，按基础预付款
			lockedPositionMargin = lockedVolume.multiply(marginConf.getBigDecimal("initial_margin"));
		else	// 收取双倍，按锁仓预付款
			lockedPositionMargin = lockedVolume.multiply(new BigDecimal(2)).multiply(marginConf.getBigDecimal("locked_position_margin"));
		return lockedPositionMargin;
	}

	/**
	 * 【固定杠杆】 保证金计算
	 * @param contractSize
	 * @param calculationType
	 * @param volumes
	 * @param leverageMultiple
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	private BigDecimal fixedLeverageMargin(Integer contractSize, SymbolCalculationType calculationType, BigDecimal volumes, BigDecimal leverageMultiple, BigDecimal startAvgPrice) {
		BigDecimal symbolMargin;
		if (calculationType == SymbolCalculationType.FOREIGN_CURRENCY) {
			// 【外汇】订单保证金 = （订单手数 * 合约大小）/ 杠杆
			symbolMargin = volumes.multiply(new BigDecimal(contractSize)).divide(leverageMultiple, 8, BigDecimal.ROUND_DOWN);
		} else {
			// 【CFD】订单保证金 = （订单手数 * 合约大小 * 开仓均价）/ 杠杆
			symbolMargin = volumes.multiply(new BigDecimal(contractSize)).multiply(startAvgPrice).divide(leverageMultiple, 8, BigDecimal.ROUND_DOWN);
		}
		return symbolMargin;
	}

	/**
	 * 【浮动杠杆】 保证金计算
	 * @param volume
	 * @param contractSize
	 * @param calculationType
	 * @param leverageMultiple
	 * @param startAvgPrice 开仓均价（杠杆模式计算保证金）
	 * @return
	 */
	private BigDecimal floatLeverage(BigDecimal volume, Integer contractSize, SymbolCalculationType calculationType, Integer leverageMultiple, BigDecimal startAvgPrice) {
		// 固定杠杆和浮动杠杆计算方式一致
		BigDecimal symbolMargin = fixedLeverageMargin(contractSize, calculationType, volume, new BigDecimal(leverageMultiple), startAvgPrice);
		return symbolMargin;
	}

	/**
	 * 统计持仓订单手数
	 * @param jsonSymbols
	 * @param symbol
	 * @param tradeDirection
	 * @param volume
	 * @param margin
	 * @param leverageMultiple
	 * @param symbolConf
	 * @param symbolMarginExchangeRate
	 */
	private void countVolume(JSONObject jsonSymbols, String symbol, TradeDirection tradeDirection, BigDecimal volume,
							 BigDecimal margin, Integer leverageMultiple, String symbolConf, String symbolMarginExchangeRate) {
		// 初始化
		JSONObject symbolInfo = new JSONObject();
		String symbolKey = symbol + ((leverageMultiple == null || leverageMultiple == 0) ? "" : leverageMultiple);
		if (jsonSymbols.containsKey(symbolKey))
			symbolInfo = jsonSymbols.getJSONObject(symbolKey);
		else {
			symbolInfo.put("buyMargin", BigDecimal.ZERO);
			symbolInfo.put("sellMargin", BigDecimal.ZERO);
			symbolInfo.put("buyVolume", BigDecimal.ZERO);
			symbolInfo.put("sellVolume", BigDecimal.ZERO);
			symbolInfo.put("symbolConf", symbolConf);
		}
		// 累加手数，开仓均价
		if (tradeDirection == TradeDirection.BUY) {
			symbolInfo.put("buyMargin", symbolInfo.getBigDecimal("buyMargin").add(margin));
			symbolInfo.put("buyVolume", symbolInfo.getBigDecimal("buyVolume").add(volume));
		} else if (tradeDirection == TradeDirection.SELL) {
			symbolInfo.put("sellMargin", symbolInfo.getBigDecimal("sellMargin").add(margin));
			symbolInfo.put("sellVolume", symbolInfo.getBigDecimal("sellVolume").add(volume));
		}
		if (symbolMarginExchangeRate != null) symbolInfo.put("symbolMarginExchangeRate", symbolMarginExchangeRate);
		jsonSymbols.put(symbolKey, symbolInfo);
	}

	private String resolveAccountCurrency(Long accountId) {
		if (accountId == null) {
			return DEFAULT_CURRENCY;
		}
		AccountEntity account = null;
		if (cacheService != null) {
			String accountStr = cacheService.cacheAccount(accountId);
			if (hasText(accountStr)) {
				account = JSON.parseObject(accountStr, AccountEntity.class);
			}
		}
		if (account != null) {
			if (hasText(account.getCurrencyUnit())) {
				return normalizeCurrency(account.getCurrencyUnit());
			}
			if (account.getAccountGroupId() != null && accountGroupService != null) {
				AccountGroupEntity accountGroup = accountGroupService.getAccountGroup(account.getAccountGroupId());
				if (accountGroup != null && hasText(accountGroup.getCurrencyUnit())) {
					return normalizeCurrency(accountGroup.getCurrencyUnit());
				}
			}
		}
		return DEFAULT_CURRENCY;
	}

	private static String normalizeCurrency(String currency) {
		if (!hasText(currency)) {
			return DEFAULT_CURRENCY;
		}
		return currency.trim().toUpperCase(Locale.ROOT);
	}

	private static boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}
}
