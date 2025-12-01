package org.trade.operation.service.impl;

import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.core.feign.IOrdersClient;
import org.trade.listener.feign.IOrderListenerClient;
import org.trade.operation.service.IProfitService;

import java.math.BigDecimal;

/**
 * 盈亏统计
 */
@Service
public class ProfitServiceImpl implements IProfitService {

	@Autowired
	private IOrderListenerClient orderListenerClient;

	@Autowired
	private IOrdersClient ordersClient;
	@Autowired
	private BladeRedis bladeRedis;

	/**
	 * 交易账号盈亏
	 *
	 * @param accountId
	 * @return
	 */
	@Override
	public BigDecimal accountProfit(Long accountId) {
		// 查询交易账号盈亏
		R<BigDecimal> accountProfitR = orderListenerClient.accountProfit(accountId);
		if (accountProfitR.isSuccess()) {
			BigDecimal bigDecimal = accountProfitR.getData();
			return null != accountProfitR.getData() ? bigDecimal : BigDecimal.valueOf(0);
		}
		return BigDecimal.valueOf(0);
	}

	/**
	 * 客户盈亏
	 *
	 * @param clientId
	 * @return
	 */
	@Override
	public BigDecimal clientProfit(Long clientId) {
		// 查询客户盈亏
		R<BigDecimal> clientProfitR = orderListenerClient.clientProfit(clientId);
		if (clientProfitR.isSuccess()) {
			BigDecimal bigDecimal = clientProfitR.getData();
			return null != clientProfitR.getData() ? bigDecimal : BigDecimal.valueOf(0);
		}
		return BigDecimal.valueOf(0);

	}

	/**
	 * 交易品种盈亏
	 *
	 * @param symbol
	 * @return
	 */
	@Override
	public BigDecimal symbolProfit(String symbol) {
		// 交易品种盈亏
		R<BigDecimal> symbolProfitR = orderListenerClient.symbolProfit(symbol);
		if (symbolProfitR.isSuccess()) {
			BigDecimal bigDecimal = symbolProfitR.getData();
			return null != symbolProfitR.getData() ? bigDecimal : BigDecimal.valueOf(0);
		}
		return BigDecimal.valueOf(0);
	}

	/**
	 * 平台盈亏
	 *
	 * @return
	 */
	@Override
	public BigDecimal platformProfit() {
		R<BigDecimal> platformProfitR = orderListenerClient.platformProfit();
		if (platformProfitR.isSuccess()) {
			BigDecimal bigDecimal = platformProfitR.getData();
			return null != platformProfitR.getData() ? bigDecimal : BigDecimal.valueOf(0);
		}
		return BigDecimal.valueOf(0);
	}
}
