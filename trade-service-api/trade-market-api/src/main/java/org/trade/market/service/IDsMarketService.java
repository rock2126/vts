package org.trade.market.service;

import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.Collections;
import java.util.List;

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

	/**
	 * A-Book 飞单：向 LP 发送对冲订单（NewOrderSingle）
	 *
	 * @param vo 对冲订单信息（datasource、orderId、symbol、buySell、qty、price）
	 * @return clOrdId 客户订单 ID（用于跟踪 ExecutionReport 回报）
	 * @throws UnsupportedOperationException 数据源不支持下单时抛出
	 */
	default String placeOrder(HedgeOrderVO vo) {
		throw new UnsupportedOperationException(
			"placeOrder not supported by datasource: " + (vo != null ? vo.getDatasource() : "null"));
	}

	/**
	 * A-Book 撤单：向 LP 发送 OrderCancelRequest (35=F)
	 *
	 * @param vo 撤单信息（datasource、orderId、clOrdId）
	 * @return true=撤单请求已发送
	 */
	default boolean cancelOrder(HedgeCancelVO vo) {
		throw new UnsupportedOperationException(
			"cancelOrder not supported by datasource: " + (vo != null ? vo.getDatasource() : "null"));
	}

	/**
	 * 产品查询：返回该行情源从 LP 查询到的可交易品种列表（由 SecurityListRequest 35=x 触发，结果来自 SecurityList 35=y）
	 *
	 * @param datasource 数据源编码
	 * @return 品种代码列表（若尚未收到响应则返回空列表）
	 */
	default List<String> querySymbols(String datasource) {
		List<String> list = StaticCacheInfo.dsSymbolListMap.get(datasource);
		return list != null ? list : Collections.emptyList();
	}
}
