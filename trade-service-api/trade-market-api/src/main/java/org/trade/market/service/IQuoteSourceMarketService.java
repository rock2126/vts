package org.trade.market.service;

import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

import java.util.Collections;
import java.util.List;

/**
 * 行情源 服务类
 */
public interface IQuoteSourceMarketService {

	/**
	 * 启动连接
	 * @param quoteSource
	 */
	void startConnect(String quoteSource);

	/**
	 * 重新连接
	 * @param quoteSource
	 */
	void reConnect(String quoteSource);

	/**
	 * 关闭连接
	 * @param quoteSource
	 */
	void closeConnect(String quoteSource);

	/**
	 * 是否连接成功
	 * @param quoteSource
	 */
	Boolean isConnect(String quoteSource);

	/**
	 * 订阅品种
	 * @param quoteSource
	 * @param symbol
	 */
	void subSymbol(String quoteSource, String symbol);

	/**
	 * 订阅全部品种
	 * @param quoteSource
	 */
	void subAllSymbol(String quoteSource);

	/**
	 * 取消订阅品种
	 * @param quoteSource
	 * @param symbol
	 */
	void unsubSymbol(String quoteSource, String symbol);

	/**
	 * 取消订阅全部品种
	 * @param quoteSource
	 */
	void unsubAllSymbol(String quoteSource);

	/**
	 * A-Book 飞单：向 LP 发送对冲订单（NewOrderSingle）
	 *
	 * @param vo 对冲订单信息（quoteSource、orderId、symbol、buySell、qty、price）
	 * @return clOrdId 客户订单 ID（用于跟踪 ExecutionReport 回报）
	 * @throws UnsupportedOperationException 行情源不支持下单时抛出
	 */
	default String placeOrder(HedgeOrderVO vo) {
		throw new UnsupportedOperationException(
			"placeOrder not supported by quoteSource: " + (vo != null ? vo.getQuoteSourceCode() : "null"));
	}

	/**
	 * A-Book 撤单：向 LP 发送 OrderCancelRequest (35=F)
	 *
	 * @param vo 撤单信息（quoteSource、orderId、clOrdId）
	 * @return true=撤单请求已发送
	 */
	default boolean cancelOrder(HedgeCancelVO vo) {
		throw new UnsupportedOperationException(
			"cancelOrder not supported by quoteSource: " + (vo != null ? vo.getQuoteSourceCode() : "null"));
	}

	/**
	 * 产品查询：返回该行情源从 LP 查询到的可交易品种列表（由 SecurityListRequest 35=x 触发，结果来自 SecurityList 35=y）
	 *
	 * @param quoteSource 行情源编码
	 * @return 品种代码列表（若尚未收到响应则返回空列表）
	 */
	default List<String> querySymbols(String quoteSource) {
		List<String> list = StaticCacheInfo.quoteSourceSymbolsMap.get(quoteSource);
		return list != null ? list : Collections.emptyList();
	}
}
