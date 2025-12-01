package org.trade.listener.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 高危用户或订单 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_LISTENER
)
public interface IHighRiskClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/listenerFeign/highRisk";

	/**
	 * 全仓高危用户
	 * @return
	 */
	@GetMapping(API_PREFIX + "/crossHighAccount")
	public R<ConcurrentHashMap<Long, BigDecimal>> crossHighAccount();

	/**
	 * 逐仓高危订单
	 * @return
	 */
	@GetMapping(API_PREFIX + "/isolatedHighBagOrder")
	public R<ConcurrentHashMap<Long, BigDecimal>> isolatedHighBagOrder();

}
