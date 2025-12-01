package org.trade.websocket.feign;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.*;
import org.trade.websocket.service.IMarketService;

/**
 * 发送价格 Feign接口类
 */
@RestController
@AllArgsConstructor
public class SendPriceClientImpl implements IPriceSendClient {

	@Autowired
	private IMarketService marketService;

	/**
	 * 发送价格
	 * @param symbolPriceDTO
	 */
	@Override
	@PostMapping(API_PREFIX + "/price")
	public void sendPrice(@RequestBody SymbolPriceDTO symbolPriceDTO) {
		marketService.sendPriceWs(symbolPriceDTO);
	}

	/**
	 * 发送深度
	 * @param symbolDepthDTO
	 */
	@Override
	@PostMapping(API_PREFIX + "/depth")
	public void sendDepth(@RequestBody SymbolDepthDTO symbolDepthDTO) {
		marketService.sendDepthWs(symbolDepthDTO);
	}
}
