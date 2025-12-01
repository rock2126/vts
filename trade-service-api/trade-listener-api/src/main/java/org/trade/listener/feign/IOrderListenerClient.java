package org.trade.listener.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * 订单监听 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_LISTENER
)
public interface IOrderListenerClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/listenerFeign/order";

	/**
	 * 交易账号实时盈亏
	 * @param accountId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/accountProfit")
	R<BigDecimal> accountProfit(@RequestParam("accountId") Long accountId);

	/**
	 * 全仓持仓单实时盈亏
	 * @param redisKey
	 * @param hashKey
	 * @return
	 */
	@GetMapping(API_PREFIX + "/bgaOrderCrossProfit")
	public R<BigDecimal> bgaOrderCrossProfit(@RequestParam("redisKey") String redisKey, @RequestParam("hashKey") String hashKey);

	/**
	 * 逐仓持仓单实时盈亏
	 * @param redisKey
	 * @param hashKey
	 * @return
	 */
	@GetMapping(API_PREFIX + "/bgaOrderIsolatedProfit")
	public R<BigDecimal> bgaOrderIsolatedProfit(@RequestParam("redisKey") String redisKey, @RequestParam("hashKey") String hashKey);

	/**
	 * 客户盈亏
	 * @param clientId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/clientProfit")
	public R<BigDecimal> clientProfit(@RequestParam("clientId") Long clientId);

	/**
	 * 交易品种盈亏
	 * @param symbol
	 * @return
	 */
	@GetMapping(API_PREFIX + "/symbolProfit")
	public R<BigDecimal> symbolProfit(@RequestParam("symbol") String symbol);

	/**
	 * 平台盈亏
	 * @return
	 */
	@GetMapping(API_PREFIX + "/platformProfit")
	public R<BigDecimal> platformProfit();

}
