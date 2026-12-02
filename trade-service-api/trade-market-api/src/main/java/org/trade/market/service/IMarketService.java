package org.trade.market.service;

import org.springblade.common.dto.SymbolDepthDTO;
import java.util.List;

/**
 * 服务类
 */
public interface IMarketService {

	/**
	 * 发送价格薄
	 * @param symbolDepthDTO
	 */
	void sendPriceBook(SymbolDepthDTO symbolDepthDTO);

	/** MT5连接同步完成后，使用该服务器的完整合约目录重新构建订阅映射。 */
	default void refreshSymbolSubscriptions(String quoteSource, List<String> symbols) {}

	/**
	 * 保存最后连接时间
	 * @param quoteSourceId
	 */
	void saveLastConnectTime(Long quoteSourceId);

}
