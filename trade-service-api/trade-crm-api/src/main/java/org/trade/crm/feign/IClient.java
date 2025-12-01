package org.trade.crm.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.vo.ClientSaveReqVO;
import org.trade.crm.vo.UserDetailVO;

import java.util.List;

/**
 * crm Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_CRM
)
public interface IClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/crmFeign/client";

	/**
	 * 验证操作权限
	 * @param clientId
	 * @return
	 */
	@GetMapping(API_PREFIX + "/getClientInfo")
	R<ClientEntity> getClientInfo(@RequestParam("clientId") Long clientId);


	@GetMapping(API_PREFIX + "/getUserDetailList")
	R<UserDetailVO> getUserDetailList(@RequestParam("userIdList") List<Long> userIdList);


	@PostMapping(API_PREFIX + "/register")
	R register(@RequestBody ClientSaveReqVO clientSaveReqVO);

	@PostMapping(API_PREFIX + "/modifyPwd")
	R modifyPwd(@RequestBody ClientSaveReqVO clientSaveReqVO);

}
