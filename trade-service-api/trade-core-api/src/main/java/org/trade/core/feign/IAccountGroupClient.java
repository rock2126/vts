package org.trade.core.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.AccountGroupEntity;

/**
 * 交易账户组 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CORE
)
public interface IAccountGroupClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/coreFeign/accountGroup";

	/**
     * 查询交易账户组信息
	 * @param accountGroupId
     * @return
     */
	@GetMapping(API_PREFIX + "/getAccountGroup")
	R<String> getAccountGroup(@RequestParam("accountGroupId") Long accountGroupId);

}
