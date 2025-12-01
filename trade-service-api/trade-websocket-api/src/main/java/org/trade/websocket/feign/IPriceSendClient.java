package org.trade.websocket.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 价格发送 Feign接口类
 */
@FeignClient(
	value = AppNameConstant.TRADE_WEBSOCKET
)
public interface IPriceSendClient {

	/**
	 * 接口前缀
	 */
	String API_PREFIX = "/wsFeign/send";

	/**
	 * 发送价格
	 * @param symbolPriceDTO
	 */
	@PostMapping(API_PREFIX + "/price")
	void sendPrice(@RequestBody SymbolPriceDTO symbolPriceDTO);

	/**
	 * 发送深度
	 * @param symbolDepthDTO
	 */
	@PostMapping(API_PREFIX + "/depth")
	void sendDepth(@RequestBody SymbolDepthDTO symbolDepthDTO);

}
