package org.trade.market.service;

import org.springblade.common.dto.SymbolDepthDTO;

/**
 * 服务类
 */
public interface IMarketService {

	/**
	 * 发送价格薄
	 * @param symbolDepthDTO
	 */
	void sendPriceBook(SymbolDepthDTO symbolDepthDTO);

	/**
	 * 保存最后连接时间
	 * @param dsId
	 */
	void saveLastConnectTime(Long dsId);

}
