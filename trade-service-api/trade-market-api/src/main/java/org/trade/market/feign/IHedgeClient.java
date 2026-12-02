package org.trade.market.feign;

import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.trade.market.vo.HedgeCancelVO;
import org.trade.market.vo.HedgeOrderVO;

/**
 * A-Book 对冲 Feign 接口
 * trade-core → trade-market
 */
@FeignClient(value = AppNameConstant.TRADE_MARKET)
public interface IHedgeClient {

	String API_PREFIX = "/tradeMarket/hedge";

	/**
	 * 提交对冲飞单
	 * @param vo 对冲订单信息
	 * @return clOrdId
	 */
	@PostMapping(API_PREFIX + "/submit")
	R<String> submitHedge(@RequestBody HedgeOrderVO vo);

	/**
	 * 撤销对冲挂单（OrderCancelRequest）
	 * @param vo 撤单信息（quoteSource, orderId, clOrdId）
	 * @return true=撤单请求已发送
	 */
	@PostMapping(API_PREFIX + "/cancel")
	R<Boolean> cancelHedge(@RequestBody HedgeCancelVO vo);
}
