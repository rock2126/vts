package org.trade.market.service;

/**
 * 行情源 服务类
 */
public interface IDsMarketService {

	/**
	 * 启动连接
	 * @param datasource
	 */
	void startConnect(String datasource);

	/**
	 * 重新连接
	 * @param datasource
	 */
	void reConnect(String datasource);

	/**
	 * 关闭连接
	 * @param datasource
	 */
	void closeConnect(String datasource);

	/**
	 * 是否连接成功
	 * @param datasource
	 */
	Boolean isConnect(String datasource);

	/**
	 * 订阅品种
	 * @param datasource
	 * @param symbol
	 */
	void subSymbol(String datasource, String symbol);

	/**
	 * 订阅全部品种
	 * @param datasource
	 */
	void subAllSymbol(String datasource);

	/**
	 * 取消订阅品种
	 * @param datasource
	 * @param symbol
	 */
	void unsubSymbol(String datasource, String symbol);

	/**
	 * 取消订阅全部品种
	 * @param datasource
	 */
	void unsubAllSymbol(String datasource);
}
