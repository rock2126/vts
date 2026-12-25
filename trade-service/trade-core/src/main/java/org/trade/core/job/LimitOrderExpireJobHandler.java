package org.trade.core.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springblade.common.constant.RedisKey;
import org.trade.core.constant.TradeCoreRedisKey;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.enums.OrderStatus;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.SymbolGTC;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountService;
import org.trade.core.service.IOrdersService;
import org.trade.core.service.ISymbolsService;

import java.util.Date;
import java.util.List;

/**
 * 限价单过期定时任务监听
 */
@Slf4j
@Component
public class LimitOrderExpireJobHandler {

	public static final String LOCK_KEY = "lock:core:job:limit-order-expire";

	@Autowired
	private IOrdersService ordersService;
	@Autowired
	private IAccountGroupService accountGroupService;
	@Autowired
	private IAccountService accountService;
	@Autowired
	private ISymbolsService symbolsService;
	@Autowired
	private BladeRedis bladeRedis;

	/**
	 * 定时监听限价单过期 [每天12点]
	 */
	@XxlJob("limitOrderExpire")
	@RedisLock(value = LOCK_KEY, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public ReturnT<String> limitOrderExpire(String param) throws Exception {
		// 查询所有委托中的限价订单
		QueryWrapper<OrdersEntity> qwOrder = new QueryWrapper<>();
		qwOrder.eq("status", "20");
		qwOrder.ne("type", "10");
		List<OrdersEntity> orderList = ordersService.list(qwOrder);

		for (OrdersEntity order : orderList) {
			try {
				// 获取最新账户组与产品配置结合
				AccountEntity account = accountService.getAccount(order.getTradeAccountId());
				if (account == null) {
					continue;
				}
				SymbolConfEntity symbolConf = accountGroupService.getSymbolConf(account.getAccountGroupId(), order.getSymbol());
				if(symbolConf != null) {
					SymbolGTC gtc = symbolConf.getGtc();
					if (gtc != SymbolGTC.CLIENT_CANCEL) {
						if (gtc == SymbolGTC.DAY_VALID || (gtc == SymbolGTC.DAY_VALID_NOT &&
							order.getType() != OrderType.STOP_LOSS_ORDER && order.getType() != OrderType.TAKE_PROFIT_ORDER)) {
							ordersService.orderCancelLock(order.getId(), order.getTradeAccountId(), OrderStatus.CANCEL, new Date(), "限价单过期");
						}
					}
				}
			} catch (Exception e) {
				log.error("异常 Exception: ", e);
			}
		}
		return ReturnT.SUCCESS;
	}

}
