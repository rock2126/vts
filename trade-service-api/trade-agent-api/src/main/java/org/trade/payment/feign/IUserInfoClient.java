package org.trade.payment.feign;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.trade.payment.LoginUserVO;
import org.trade.payment.dto.*;
import org.trade.payment.vo.*;
import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 支付出单Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_AGENT
)
public interface IUserInfoClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/agent/getUserInfo";



	@GetMapping(API_PREFIX + "/getUserInfo")
	R<UserInfoVO> getUserInfo(@SpringQueryMap  UserInfoReqDTO userInfoReqDTO);


	@GetMapping(API_PREFIX + "/getUserAccount")
	R<LoginUserVO> getUserAccount(@SpringQueryMap  UserInfoReqDTO userInfoReqDTO);


	@PostMapping(API_PREFIX + "/regNotification")
	R regNotification(@RequestBody RegNotificationReqDTO regNotificationReqDTO);
}
