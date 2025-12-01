package org.trade.listener.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.listener.vo.StaticUpdateBagOrderVO;

import java.math.BigDecimal;

/**
 * 操作静态缓存 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_LISTENER
)
public interface IStaticCacheClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/listenerFeign/staticCache";

	/**
	 * 更新持仓单静态缓存
	 * @param staticUpdateBagOrderVO
	 * @return
	 */
	@PostMapping(API_PREFIX + "/updateBagOrder")
	R<Boolean> updateBagOrder(@RequestBody StaticUpdateBagOrderVO staticUpdateBagOrderVO);

	/**
	 * 移除持仓单静态缓存
	 * @param redisKey
	 * @param hashKey
	 * @param marginType
	 * @param tradeAccountId
	 * @return
	 */
	@PostMapping(API_PREFIX + "/removeBagOrder")
	R<Boolean> removeBagOrder(@RequestParam("redisKey") String redisKey,
							  @RequestParam("hashKey") String hashKey,
							  @RequestParam("marginType") String marginType,
							  @RequestParam("tradeAccountId") Long tradeAccountId);

	/**
	 * 移除交易账户静态缓存
	 * @param accountId
	 * @return
	 */
	@PostMapping(API_PREFIX + "/removeAccount")
	R<Boolean> removeAccount(@RequestParam("accountId") Long accountId);

	/**
	 * 移除交易账户组静态缓存
	 * @param accountGroupId
	 * @return
	 */
	@PostMapping(API_PREFIX + "/removeAccountGroup")
	R<Boolean> removeAccountGroup(@RequestParam("accountGroupId") Long accountGroupId);

}
