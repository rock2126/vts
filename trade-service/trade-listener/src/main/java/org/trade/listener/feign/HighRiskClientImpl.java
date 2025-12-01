package org.trade.listener.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.listener.conf.StaticCache;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 高危用户或订单 Feign接口类
 */
@RestController
@AllArgsConstructor
public class HighRiskClientImpl implements IHighRiskClient {

	/**
	 * 全仓高危用户
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/crossHighAccount")
	public R<ConcurrentHashMap<Long, BigDecimal>> crossHighAccount() {
		if (CollectionUtils.isEmpty(StaticCache.accountCrossHighMap)) {
			return R.data(new ConcurrentHashMap<>());
		}
		return R.data(StaticCache.accountCrossHighMap);
	}

	/**
	 * 逐仓高危订单
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/isolatedHighBagOrder")
	public R<ConcurrentHashMap<Long, BigDecimal>> isolatedHighBagOrder() {
		if (CollectionUtils.isEmpty(StaticCache.accountIsolatedHighMap)) {
			return R.data(new ConcurrentHashMap<>());
		}
		return R.data(StaticCache.accountIsolatedHighMap);
	}
}
