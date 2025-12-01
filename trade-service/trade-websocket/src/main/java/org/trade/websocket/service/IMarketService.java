package org.trade.websocket.service;

import org.springblade.common.dto.SymbolDepthDTO;
import org.springblade.common.dto.SymbolPriceDTO;

/**
 * 行情处理 服务类
 */
public interface IMarketService {

	/**
	 * 发送报价 websocket
	 * @param symbolPriceDTO
	 */
	void sendPriceWs(SymbolPriceDTO symbolPriceDTO);

	/**
	 * 发送深度 websocket
	 * @param symbolDepthDTO
	 */
	void sendDepthWs(SymbolDepthDTO symbolDepthDTO);

}
