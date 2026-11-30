package org.trade.listener.service.impl;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.service.IOrderMarginListener;
import org.trade.listener.service.IOrderService;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 订单保证金监听 服务实现类
 */
@Slf4j
@Service
public class OrderMarginListenerImpl implements IOrderMarginListener {

	public static ThreadPoolExecutor orderProfitThreadPool = new ThreadPoolExecutor(
		4, 8, 100, TimeUnit.SECONDS, new LinkedBlockingQueue<>(50000));

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IOrderService orderService;

	/**
	 * 订单计算盈亏处理线程
	 * @param buyPrice
	 * @param sellPrice
	 * @param symbol
	 * @param accountGroupId
	 * @return
	 */
	@Override
	public Integer orderProfitThread(BigDecimal buyPrice, BigDecimal sellPrice, String symbol, String accountGroupId) {
		if (StaticCache.bagOrderMap == null || StaticCache.bagOrderMap.get(RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":" + accountGroupId) == null) return 0;
		Collection<Object> bagOrderList = StaticCache.bagOrderMap.get(RedisKey.BAG_ORDER_ORDERS + ":" + symbol + ":" + accountGroupId).values();
		if (bagOrderList == null) return 0;

		for (Object bagOrderObj : bagOrderList) {
			BagOrderEntity bagOrder = (BagOrderEntity) bagOrderObj;
			SymbolConfEntity symbolConf = JSON.parseObject(bagOrder.getConf(), SymbolConfEntity.class);
			// 线程处理逻辑
			orderProfitThreadPool.execute(() -> {
				orderService.profitOrLoss(bagOrder.getId(), bagOrder.getTradeAccountId(), bagOrder.getAccountGroupId(), bagOrder.getSymbol(), bagOrder.getBuySell(), bagOrder.getMarginType(), bagOrder.getStartPrice(),
					bagOrder.getOrderVolume(), bagOrder.getHandlingFees().subtract(bagOrder.getPaidHandlingFees() == null ? BigDecimal.ZERO : bagOrder.getPaidHandlingFees()), bagOrder.getInterestFees(), symbolConf.getContractSize(), symbolConf.getProfitCurrency(), sellPrice, buyPrice);
			});
		}

		return bagOrderList.size();
	}
}
