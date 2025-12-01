package org.trade.listener.feign;

import io.jsonwebtoken.lang.Assert;
import lombok.AllArgsConstructor;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.MarginType;
import org.trade.core.feign.IAccountClient;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IOrderService;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 订单监听 Feign接口类
 */
@RestController
@AllArgsConstructor
public class OrderListenerClientImpl implements IOrderListenerClient {

	@Autowired
	private IOrderService orderService;
	@Autowired
	private IAccountClient accountClient;
	@Autowired
	private BladeRedis bladeRedis;

	/**
	 * 交易账号实时盈亏
	 * @param accountId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/accountProfit")
	public R<BigDecimal> accountProfit(@RequestParam("accountId") Long accountId) {
		return R.data(orderService.getAccountProfit(accountId));
	}

	/**
	 * 全仓持仓单实时盈亏
	 * @param redisKey
	 * @param hashKey
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/bgaOrderCrossProfit")
	public R<BigDecimal> bgaOrderCrossProfit(@RequestParam("redisKey") String redisKey, @RequestParam("hashKey") String hashKey) {
		return R.data(StaticCache.getBagOrderCrossProfit(redisKey, hashKey));
	}

	/**
	 * 逐仓持仓单实时盈亏
	 * @param redisKey
	 * @param hashKey
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/bgaOrderIsolatedProfit")
	public R<BigDecimal> bgaOrderIsolatedProfit(@RequestParam("redisKey") String redisKey, @RequestParam("hashKey") String hashKey) {
		return R.data(StaticCache.getBagOrderIsolatedProfit(redisKey, hashKey));
	}

	/**
	 * 客户盈亏
	 * @param clientId
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/clientProfit")
	public R<BigDecimal> clientProfit(@RequestParam("clientId") Long clientId) {
		// 查询客户交易账号
		R<List<AccountEntity>> clientAccountR = accountClient.getClientAccount(clientId);
		Assert.isTrue(clientAccountR.isSuccess(), "查询客户交易账号失败");
		List<AccountEntity> accountList = clientAccountR.getData();

		// 统计全仓、逐仓盈亏
		BigDecimal clientProfit = BigDecimal.ZERO;
		for (AccountEntity accountEntity: accountList) {
			BigDecimal accountProfit = orderService.getAccountProfit(accountEntity.getId());
			if (accountProfit != null) clientProfit = clientProfit.add(accountProfit);
		}
		return R.data(clientProfit);
	}

	/**
	 * 交易品种盈亏
	 * @param symbol
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/symbolProfit")
	public R<BigDecimal> symbolProfit(@RequestParam("symbol") String symbol) {
		// 查询交易品种订单 key
		Set<String> symbolKeys = bladeRedis.keys(RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":*");
		// 累计每笔订单盈亏
		BigDecimal symbolProfit = BigDecimal.ZERO;
		for (String symbolKey : symbolKeys) {
			// 查询遍历品种所有订单
			List<Object> orderValues = bladeRedis.getHashOps().values(symbolKey);
			for (Object obj : orderValues) {
				BagOrderEntity bagOrder = (BagOrderEntity) obj;
				// 查询每笔订单盈亏
				String orderKey = bagOrder.getMarginType() == MarginType.CROSS_MARGIN ? RedisKey.BAG_ORDER_CROSS : RedisKey.BAG_ORDER_ISOLATED;
				String redisKey = orderKey + ":" + bagOrder.getTradeAccountId();
				String hashKey = bagOrder.getSymbol() + ":" + bagOrder.getAccountGroupId() + ":" + bagOrder.getId();

				BigDecimal bagOrderProfit = BigDecimal.ZERO;
				if (bagOrder.getMarginType() == MarginType.CROSS_MARGIN)  bagOrderProfit = StaticCache.getBagOrderCrossProfit(redisKey, hashKey);
				else bagOrderProfit = StaticCache.getBagOrderIsolatedProfit(redisKey, hashKey);
				symbolProfit = symbolProfit.add(bagOrderProfit);
			}
		}
		return R.data(symbolProfit);
	}

	/**
	 * 平台盈亏
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/platformProfit")
	public R<BigDecimal> platformProfit() {
		BigDecimal platformProfit = BigDecimal.ZERO;
		// 累计全仓盈亏
		Collection<ConcurrentHashMap<Object, Object>> crossValues = StaticCache.accountCrossProfitMap.values();
		for (ConcurrentHashMap<Object, Object> crossValue : crossValues) {
			Collection<Object> bagOrderCrossProfits = crossValue.values();
			for (Object obj : bagOrderCrossProfits) {
				if (obj instanceof BigDecimal)
					platformProfit = platformProfit.add((BigDecimal) obj);
			}
		}
		// 累计逐仓盈亏
		Collection<ConcurrentHashMap<Object, Object>> isolatedValues = StaticCache.accountIsolatedProfitMap.values();
		for (ConcurrentHashMap<Object, Object> isolatedValue : isolatedValues) {
			Collection<Object> bagOrderIsolatedProfits = isolatedValue.values();
			for (Object obj : bagOrderIsolatedProfits) {
				if (obj instanceof BigDecimal)
					platformProfit = platformProfit.add((BigDecimal) obj);
			}
		}
		return R.data(platformProfit);
	}
}
