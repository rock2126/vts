package org.trade.crm.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 经理 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CRM
)
public interface ITradeAccountGroupClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/crmFeign/manager";

	/**
	 * 验证操作权限
	 * @param clientId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/operateAuth")
	R<Boolean> operateAuth(@RequestParam("clientId") Long clientId);

}
