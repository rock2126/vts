package org.trade.listener.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.enums.MarginType;
import org.trade.listener.conf.StaticCache;
import org.trade.listener.vo.StaticUpdateBagOrderVO;

import java.math.BigDecimal;

/**
 * 操作静态缓存 Feign接口类
 */
@RestController
@AllArgsConstructor
public class StaticCacheClientImpl implements IStaticCacheClient {

	/**
	 * 更新持仓单静态缓存
	 * @param staticUpdateBagOrderVO
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/updateBagOrder")
	public R<Boolean> updateBagOrder(@RequestBody StaticUpdateBagOrderVO staticUpdateBagOrderVO) {
		StaticCache.updateBagOrder(staticUpdateBagOrderVO.getRedisKey(), staticUpdateBagOrderVO.getHashKey(), staticUpdateBagOrderVO.getBagOrder());
		return R.data(true);
	}

	/**
	 * 移除持仓单静态缓存
	 * @param redisKey
	 * @param hashKey
	 * @param marginType
	 * @param tradeAccountId
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/removeBagOrder")
	public R<Boolean> removeBagOrder(@RequestParam("redisKey") String redisKey,
									 @RequestParam("hashKey") String hashKey,
									 @RequestParam("marginType") String marginType,
									 @RequestParam("tradeAccountId") Long tradeAccountId) {
		StaticCache.removeBagOrder(redisKey, hashKey, MarginType.valueOf(marginType), tradeAccountId);
		return R.data(true);
	}

	/**
	 * 移除交易账户静态缓存
	 * @param accountId
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/removeAccount")
	public R<Boolean> removeAccount(@RequestParam("accountId") Long accountId) {
		StaticCache.removeAccount(accountId);
		return R.data(true);
	}

	/**
	 * 移除交易账户组静态缓存
	 * @param accountGroupId
	 * @return
	 */
	@Override
	@PostMapping(API_PREFIX + "/removeAccountGroup")
	public R<Boolean> removeAccountGroup(@RequestParam("accountGroupId") Long accountGroupId) {
		StaticCache.removeAccountGroup(accountGroupId);
		return R.data(true);
	}
}
