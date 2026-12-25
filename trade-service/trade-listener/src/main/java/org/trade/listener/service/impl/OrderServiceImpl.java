package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.common.enums.MessagePushEnum;
import org.springblade.common.vo.TemplateEmailVO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.vo.TemplateMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.dto.BagOrderStopOutDTO;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.TradeDirection;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.IAccountGroupClient;
import org.trade.core.feign.IOrdersClient;
import org.trade.core.feign.ISymbolsClient;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.constant.KeyConstant;
import org.trade.listener.param.MarginListenerParams;
import org.trade.listener.service.IExchangeSettlementService;
import org.trade.listener.service.IOrderService;
import org.trade.listener.service.IRedisService;
import org.trade.listener.service.ISendMessageService;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 保证金 服务实现类
 */
@Slf4j
@Service
@RefreshScope
public class OrderServiceImpl implements IOrderService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IRedisService redisService;
	@Autowired
	private IExchangeSettlementService exchangeSettlementService;
	@Autowired
	private ISymbolsClient symbolsClient;
	@Autowired
	private IAccountClient accountClient;
	@Autowired
	private IAccountGroupClient accountGroupClient;
	@Autowired
	private IOrdersClient ordersClient;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	@Autowired
	private RedisTemplate redisTemplate;

	@Autowired
	private IUserClient userClient;

	@Autowired
	private ISendMessageService sendMessageService;

	/**
	 * 计算盈亏
	 * @param id
	 * @param tradeAccountId
	 * @param accountGroupId
	 * @param symbol
	 * @param buySell
	 * @param marginType
	 * @param startPrice
	 * @param orderVolume
	 * @param handlingFees
	 * @param interestFees
	 * @param contractSize
	 * @param profitCurrency
	 * @param sellPrice
	 * @param buyPrice
	 */
	@Override
	public void profitOrLoss(Long id, Long tradeAccountId, Long accountGroupId, String symbol, TradeDirection buySell, MarginType marginType, BigDecimal startPrice, BigDecimal orderVolume,
							 BigDecimal handlingFees, BigDecimal interestFees, Integer contractSize, String profitCurrency, BigDecimal sellPrice, BigDecimal buyPrice) {

		// 获取价格, BUY方向的成交价格取买盘，SELL方向的成交价格取卖盘
		BigDecimal price = buySell == TradeDirection.BUY ? buyPrice : sellPrice;

		// 计算盈亏
		BigDecimal profitOrLoss = BigDecimal.ZERO;
		if (buySell == TradeDirection.BUY) {
			// 盈亏 = (平仓卖价格 - 建仓买价格) * 手数 * 合约单位
			profitOrLoss = price.subtract(startPrice).multiply(orderVolume).multiply(new BigDecimal(contractSize));
//			log.info("{}, {}, 【订单】： {}, ({} - {}) * {} * {} = {}", buyPrice, sellPrice, id, price, startPrice, orderVolume, contractSize, profitOrLoss);
		} else if (buySell == TradeDirection.SELL) {
			// 盈亏 = (建仓卖价格 - 平仓买价格) * 手数 * 合约单位
			profitOrLoss = startPrice.subtract(price).multiply(orderVolume).multiply(new BigDecimal(contractSize));
//			log.info("{}, {}, 【订单】： {}, ({} - {}) * {} * {} = {}", buyPrice, sellPrice, id, startPrice, price, orderVolume, contractSize, profitOrLoss);
		}
		// profitOrLoss 盈利货币 转换汇率 账户结算货币（默认 USD）
		String accountCurrency = resolveAccountCurrency(tradeAccountId, accountGroupId);
		if (profitCurrency != null && !profitCurrency.equalsIgnoreCase(accountCurrency) && profitOrLoss.compareTo(BigDecimal.ZERO) != 0) {
			profitOrLoss = exchangeSettlementService.exchangeSettlement(profitCurrency, profitOrLoss, accountCurrency);
		}
		// 订单盈亏 = 盈亏 + 手续费 + 库存费
		profitOrLoss = profitOrLoss.add(handlingFees).add(interestFees);

		// 盈亏存储reids
		// redisService.updateProfit(marginType, symbol, tradeAccountId, accountGroupId, id, profitOrLoss);

		// 盈亏更新
		String redisKey = marginType == MarginType.ISOLATED_MARGIN ? RedisKey.BAG_ORDER_ISOLATED : RedisKey.BAG_ORDER_CROSS;
		redisKey = redisKey + ":" + tradeAccountId;
		String bagOrderKey = symbol + ":" + accountGroupId + ":" + id;
		if (marginType == MarginType.ISOLATED_MARGIN) StaticCache.updateIsolatedValue(redisKey, bagOrderKey, profitOrLoss);
		else  StaticCache.updateCrossValue(redisKey, bagOrderKey, profitOrLoss);
	}

	/**
	 * 统计交易账户盈亏
	 * @param accountId
	 * @return
	 */
	@Override
	public BigDecimal getAccountProfit(Long accountId) {
		BigDecimal crossProfit = getAccountCrossProfit(accountId);
		BigDecimal isolatedProfit = getAccountIsolatedProfit(accountId);
		return crossProfit.add(isolatedProfit);
	}

	/**
	 * 统计账号全仓盈亏
	 * @param accountId
	 * @return
	 */
	public BigDecimal getAccountCrossProfit(Long accountId) {
		ConcurrentHashMap<Object, Object> crossProfitEntries = StaticCache.accountCrossProfitMap.get(RedisKey.BAG_ORDER_CROSS + ":" + accountId);
		BigDecimal crossProfit = BigDecimal.ZERO;
		if (crossProfitEntries != null) {
			for (Object keyObj : crossProfitEntries.keySet()) {
				if (crossProfitEntries.containsKey(keyObj) && crossProfitEntries.get(keyObj) instanceof BigDecimal)
					crossProfit = crossProfit.add((BigDecimal) crossProfitEntries.get(keyObj));
			}
		}
		return crossProfit;
	}

	/**
	 * 统计账号逐仓盈亏
	 * @param accountId
	 * @return
	 */
	public BigDecimal getAccountIsolatedProfit(Long accountId) {
		ConcurrentHashMap<Object, Object> accountIsolatedProfitMap = StaticCache.accountIsolatedProfitMap.get(RedisKey.BAG_ORDER_ISOLATED + ":" + accountId);
		BigDecimal isolatedProfit = BigDecimal.ZERO;
		if (accountIsolatedProfitMap != null) {
			for (Object key : accountIsolatedProfitMap.keySet()) {
				if (accountIsolatedProfitMap.containsKey(key) && accountIsolatedProfitMap.get(key) instanceof BigDecimal)
					isolatedProfit = isolatedProfit.add((BigDecimal) accountIsolatedProfitMap.get(key));
			}
		}
		return isolatedProfit;
	}

	/**
	 * 按用户保证金比例强制平仓 【全仓】
	 * @param accountId
	 */
	@Override
	public void marginRatioCross(Long accountId) {
		try {
			// 获取账户全仓盈亏
			BigDecimal accountCrossProfit = getAccountCrossProfit(accountId);
			// 获取用户信息
			AccountEntity account = getAccount(accountId);
			// 获取用户组信息
			AccountGroupEntity accountGroup = getAccountGroup(account.getAccountGroupId());

			// 净值 = 余额 - 逐仓占用保证金 + 用户盈亏
			BigDecimal netValue = account.getMoney().subtract(account.getIsolatedMargin()).add(accountCrossProfit);
			// 可用保证金 = 净值 - 逐仓占用保证金
			// 保证金比例 = (净值 / 全仓已用保证金) * 100
			BigDecimal marginRatio = BigDecimal.ZERO;
			if (account.getMargin().compareTo(BigDecimal.ZERO) > 0)
				marginRatio = netValue.divide(account.getMargin(), 8, BigDecimal.ROUND_DOWN).multiply(new BigDecimal(100));

			log.info("【全仓】账号ID：{}，盈亏：{}，净值：{}，基础保证金：{}，保证金比例：{}，强平比例：{}", accountId, accountCrossProfit, netValue, account.getMargin(), marginRatio, accountGroup.getCompelCloseRatio());
			// 1、达到强制平仓条件的进行强制平仓处理。 2、达到低风险的转入低风险存储
			if (marginRatio.compareTo(BigDecimal.ZERO) != 0 && marginRatio.compareTo(new BigDecimal(accountGroup.getCompelCloseRatio())) < 0) {
				ConcurrentHashMap<Object, Object> crossEntries = StaticCache.accountCrossProfitMap.get(RedisKey.BAG_ORDER_CROSS + ":" + accountId);
				if (crossEntries != null && crossEntries.size() > 0 && crossEntries.values().size() > 0) {
					// 达到强制平仓条件的进行强制平仓处理，强制平仓亏损最大的订单
					BigDecimal profitMin = null;
					String bagOrderInfo = null;
					for (Map.Entry<Object, Object> object : crossEntries.entrySet()) {
						BigDecimal profit = object.getValue() instanceof BigDecimal ? (BigDecimal) object.getValue() : BigDecimal.ZERO;
						if (profitMin == null || profitMin.compareTo(profit) > 0) {
							profitMin = profit;
							bagOrderInfo = (String) object.getKey();
						}
					}
					if (bagOrderInfo != null) {
						String[] bagOrderSplit = bagOrderInfo.split(":");
						if (bagOrderSplit.length == 3) {
							log.warn("爆仓：{}, 【全仓】账号ID：{}，盈亏：{}，净值：{}，基础保证金：{}，保证金比例：{}", bagOrderInfo, accountId, accountCrossProfit, netValue, account.getMargin(), marginRatio);
							BagOrderEntity bagOrder = StaticCache.getBagOrder(
								RedisKey.BAG_ORDER_ORDERS + ":" + bagOrderSplit[0] + ":" + bagOrderSplit[1], bagOrderSplit[2]);
							if (bagOrder != null) {
								// 查询订单信息，创建反方向订单强制平仓
								BagOrderStopOutDTO bagOrderStopOutDTO = new BagOrderStopOutDTO();
								BeanUtils.copyProperties(bagOrder, bagOrderStopOutDTO);
								bagOrderStopOutDTO.setExecuteOrderId(bagOrder.getId());
								bagOrderStopOutDTO.setType(OrderType.MARKET_ORDER);
								bagOrderStopOutDTO.setCreateReason(OrderCreateReason.STOP_OUT);
								bagOrderStopOutDTO.setBuySell(bagOrderStopOutDTO.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);
								// 发送消息队列(爆仓)
								rabbitTemplate.convertAndSend(RabbitMqConstant.CORE_CREATE_ORDER_QUEUE, JSON.toJSONString(bagOrderStopOutDTO));
								MarginListenerParams marginListenerParams=new MarginListenerParams();
								marginListenerParams.setOrderType(bagOrderStopOutDTO.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL.getName() : TradeDirection.BUY.getName());
								marginListenerParams.setAccountId(account.getId());
								marginListenerParams.setClientId(account.getClientId());
								marginListenerParams.setOrderId(bagOrder.getId());
								marginListenerParams.setTradeAccountId( bagOrderStopOutDTO.getTradeAccountId());
								marginListenerParams.setTradeVolume(bagOrderStopOutDTO.getOrderVolume());
								marginListenerParams.setPrice(bagOrder.getClosePrice());
								// 发送强制平仓消息提醒
								sendMessageService.msgMarginListenerPush(marginListenerParams);
								// 移除本地缓存
								StaticCache.removeBagOrder(RedisKey.BAG_ORDER_ORDERS + ":" + bagOrderSplit[0] + ":" + bagOrderSplit[1],
									bagOrderSplit[2], bagOrder.getMarginType(), bagOrder.getTradeAccountId());
							} else {
								log.error("异常订单：{}, {}", RedisKey.BAG_ORDER_CROSS + ":" + accountId, bagOrderInfo);
							}
						}
					}
				}
			} else if (marginRatio.compareTo(new BigDecimal(accountGroup.getAddAdvanceCharge())) < 0) {
				// 发送消息提醒用户追加预付款
				sendMessageService.msgMarginPush(marginRatio, account.getClientId(),accountId);
				// 保证金比例低于追加预付款比例，存储高危
				StaticCache.accountCrossHighMap.put(accountId, marginRatio);
			} else if (marginRatio.compareTo(new BigDecimal(accountGroup.getAddAdvanceCharge())) >= 0) {
				// 保证金比例高于追加预付款比例，移出高危
				StaticCache.accountCrossHighMap.remove(accountId);
			}
		} catch (Exception e) {
			log.error("异常 Exception: ", e);
		}
	}

	/**
	 * 按订单保证金比例强制平仓 【逐仓】
	 * @param accountId
	 * @param redisHashKey
	 * @param orderIsolatedProfit
	 */
	@Override
	public void marginRatioIsolated(Long accountId, String redisHashKey, BigDecimal orderIsolatedProfit) {
		try {
			String[] bagOrderSplit = redisHashKey.split(":");
			if (bagOrderSplit.length == 3) {
				// 获取逐仓订单
				BagOrderEntity isolatedBagOrder = StaticCache.getBagOrder(RedisKey.BAG_ORDER_ORDERS + ":" + bagOrderSplit[0] + ":" + bagOrderSplit[1], bagOrderSplit[2]);

				if (isolatedBagOrder != null) {
					// 获取用户组信息
					AccountGroupEntity accountGroup = getAccountGroup(isolatedBagOrder.getAccountGroupId());

					// 订单占用保证金 (余额)
					BigDecimal occupyMargin = isolatedBagOrder.getOrderMargin();
					// 订单基础保证金
					BigDecimal orderMargin = isolatedBagOrder.getOrderBaseMargin();
					// 净值 = 余额 + 用户盈亏
					BigDecimal netValue = occupyMargin.add(orderIsolatedProfit);
					// 可用保证金 = 净值 - 占用保证金
					// 保证金比例 = (净值 / 订单基础保证金) * 100
					BigDecimal marginRatio = BigDecimal.ZERO;
					if (orderMargin.compareTo(BigDecimal.ZERO) > 0)
						marginRatio = netValue.divide(orderMargin, 8, BigDecimal.ROUND_DOWN).multiply(new BigDecimal(100));

					log.info("【逐仓】{}，盈亏：{}，净值：{}，基础保证金：{}，保证金比例：{}，强平比例：{}", redisHashKey, orderIsolatedProfit, netValue, orderMargin, marginRatio, accountGroup.getCompelCloseRatio());
					// 1、达到强制平仓条件的进行强制平仓处理。 2、达到低风险的提示
					if (marginRatio.compareTo(new BigDecimal(accountGroup.getCompelCloseRatio())) < 0) {
						log.warn("爆仓：{}, 【逐仓】订单ID：{}，盈亏：{}，净值：{}，基础保证金：{}，保证金比例：{}", redisHashKey, redisHashKey, orderIsolatedProfit, netValue, orderMargin, marginRatio);
						// 查询订单信息，创建反方向订单强制平仓
						BagOrderStopOutDTO bagOrderStopOutDTO = new BagOrderStopOutDTO();
						BeanUtils.copyProperties(isolatedBagOrder, bagOrderStopOutDTO);
						bagOrderStopOutDTO.setExecuteOrderId(isolatedBagOrder.getId());
						bagOrderStopOutDTO.setType(OrderType.MARKET_ORDER);
						bagOrderStopOutDTO.setCreateReason(OrderCreateReason.STOP_OUT);
						bagOrderStopOutDTO.setBuySell(bagOrderStopOutDTO.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL : TradeDirection.BUY);
						// 发送消息队列(爆仓)
						rabbitTemplate.convertAndSend(RabbitMqConstant.CORE_CREATE_ORDER_QUEUE, JSON.toJSONString(bagOrderStopOutDTO));
						// 发送强制平仓消息提醒
						MarginListenerParams marginListenerParams=new MarginListenerParams();
						marginListenerParams.setOrderType(bagOrderStopOutDTO.getBuySell() == TradeDirection.BUY ? TradeDirection.SELL.getName() : TradeDirection.BUY.getName());
						marginListenerParams.setAccountId(accountId);
						marginListenerParams.setClientId(null);
						marginListenerParams.setOrderId(isolatedBagOrder.getId());
						marginListenerParams.setTradeAccountId(isolatedBagOrder.getTradeAccountId());
						marginListenerParams.setTradeVolume(isolatedBagOrder.getOrderVolume());
						marginListenerParams.setPrice(isolatedBagOrder.getClosePrice());
						sendMessageService.msgMarginListenerPush(marginListenerParams);
						// 移除本地缓存
						StaticCache.removeBagOrder(RedisKey.BAG_ORDER_ORDERS + ":" + bagOrderSplit[0] + ":" + bagOrderSplit[1],
							bagOrderSplit[2], isolatedBagOrder.getMarginType(), isolatedBagOrder.getTradeAccountId());
					} else if (marginRatio.compareTo(new BigDecimal(accountGroup.getAddAdvanceCharge())) < 0) {
						// 发送消息提醒用户追加预付款
						sendMessageService.msgMarginOrderPush(marginRatio,accountId, isolatedBagOrder.getTradeAccountId(), isolatedBagOrder.getId());
						// 保证金比例低于追加预付款比例，存储高危
						StaticCache.accountIsolatedHighMap.put(isolatedBagOrder.getId(), marginRatio);
					} else if (marginRatio.compareTo(new BigDecimal(accountGroup.getAddAdvanceCharge())) >= 0) {
						// 保证金比例高于追加预付款比例，移出高危
						StaticCache.accountIsolatedHighMap.remove(isolatedBagOrder.getId());
					}
				} else {
					log.error("异常订单：{}，{}", RedisKey.BAG_ORDER_ISOLATED + ":" + accountId, redisHashKey);
				}
			}
		} catch (Exception e) {
			log.error("异常 Exception: ", e);
		}
	}

	/**
	 * 持仓订单静态资源初始化
	 */
	@Override
	public void bagOrderStaticInit() {
		// 全部订单
		List<String> bagOrderKeys = redisService.getKeys(RedisKey.BAG_ORDER_ORDERS);
		for (String bagOrderKey : bagOrderKeys) {
			Map<Object, Object> entries = bladeRedis.getHashOps().entries(bagOrderKey);
			StaticCache.bagOrderMap.put(bagOrderKey, new ConcurrentHashMap<>(entries));
		}
		// 全仓
		List<String> crossKeys = redisService.getKeys(RedisKey.BAG_ORDER_CROSS);
		for (String crossKey : crossKeys) {
			Map<Object, Object> entries = bladeRedis.getHashOps().entries(crossKey);
			StaticCache.accountCrossProfitMap.put(crossKey, new ConcurrentHashMap<>(entries));
		}
		// 逐仓
		List<String> isolatedKeys = redisService.getKeys(RedisKey.BAG_ORDER_ISOLATED);
		for (String isolatedKey : isolatedKeys) {
			Map<Object, Object> entries = bladeRedis.getHashOps().entries(isolatedKey);
			StaticCache.accountIsolatedProfitMap.put(isolatedKey, new ConcurrentHashMap<>(entries));
		}
	}

	/**
	 * 获取账户信息
	 * @param accountId
	 * @return
	 */
	private AccountEntity getAccount(Long accountId) {
		if (accountId == null) {
			return null;
		}
		AccountEntity account = null;
		if (StaticCache.accountMap.containsKey(accountId)) account = StaticCache.accountMap.get(accountId);
		else if (accountClient != null) {
			R<AccountEntity> accountR = accountClient.getAccount(accountId);
			account = accountR != null ? accountR.getData() : null;
			if (account != null) StaticCache.accountMap.put(accountId, account);
		}
		return account;
	}

	/**
	 * 获取账户组信息
	 * @param accountGroupId
	 * @return
	 */
	private AccountGroupEntity getAccountGroup(Long accountGroupId) {
		if (accountGroupId == null) {
			return null;
		}
		AccountGroupEntity accountGroup = null;
		if (StaticCache.accountGroupMap.containsKey(accountGroupId))
			accountGroup = StaticCache.accountGroupMap.get(accountGroupId);
		else if (accountGroupClient != null) {
			R<String> accountGroupR = accountGroupClient.getAccountGroup(accountGroupId);
			accountGroup = accountGroupR != null ? JSON.parseObject(accountGroupR.getData(), AccountGroupEntity.class) : null;
			if (accountGroup != null) StaticCache.accountGroupMap.put(accountGroupId, accountGroup);
		}
		return accountGroup;
	}

	private String resolveAccountCurrency(Long tradeAccountId, Long accountGroupId) {
		AccountEntity account = getAccount(tradeAccountId);
		if (account != null && hasText(account.getCurrencyUnit())) {
			return account.getCurrencyUnit().trim().toUpperCase(Locale.ROOT);
		}
		Long resolvedGroupId = accountGroupId != null ? accountGroupId : (account != null ? account.getAccountGroupId() : null);
		AccountGroupEntity accountGroup = getAccountGroup(resolvedGroupId);
		if (accountGroup != null && hasText(accountGroup.getCurrencyUnit())) {
			return accountGroup.getCurrencyUnit().trim().toUpperCase(Locale.ROOT);
		}
		return "USD";
	}

	private static boolean hasText(String value) {
		return value != null && !value.trim().isEmpty();
	}



}
