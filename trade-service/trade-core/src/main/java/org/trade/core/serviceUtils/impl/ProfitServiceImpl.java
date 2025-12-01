package org.trade.core.serviceUtils.impl;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springblade.common.constant.RedisKey;
import org.trade.core.serviceUtils.IProfitService;
import org.trade.core.serviceUtils.IRedisService;
import org.trade.listener.feign.IOrderListenerClient;

import java.math.BigDecimal;


/**
 * 盈亏统计
 */
@Slf4j
@Service
public class ProfitServiceImpl implements IProfitService {

	@Autowired
	private IOrderListenerClient orderListenerClient;
	@Autowired
	private IRedisService redisService;

	/**
	 * 持仓订单-报价&盈亏
	 * @param asgoArrayStr
	 * @return
	 */
	@Override
	public JSONObject bgaOrderPriceProfit(String asgoArrayStr) {
		String[] asgoArray = asgoArrayStr.split(",");
		JSONObject returnPriceProfit = new JSONObject();
		for (String asgo: asgoArray) {
			try {
				String[] asgos = asgo.split("-");
				if (asgos.length == 4) {
					String tradeAccountId = asgos[0];
					String symbol = asgos[1];
					String tradeAccountGroupId = asgos[2];
					String bagOrderId = asgos[3];

					JSONObject priceProfit = new JSONObject();
					// 从redis中查询报价
					JSONObject priceJson = redisService.getPriceJsonReturn(symbol + "-" + tradeAccountGroupId);
					priceProfit.put("price", priceJson);
					// 从redis中查询订单盈亏
					R<BigDecimal> profitR = orderListenerClient.bgaOrderCrossProfit(RedisKey.BAG_ORDER_CROSS + ":" + tradeAccountId, symbol + ":" + tradeAccountGroupId + ":" + bagOrderId);
					if (!profitR.isSuccess() || profitR.getData()==null || profitR.getData().compareTo(BigDecimal.ZERO) == 0)
						profitR = orderListenerClient.bgaOrderIsolatedProfit(RedisKey.BAG_ORDER_ISOLATED + ":" + tradeAccountId, symbol + ":" + tradeAccountGroupId + ":" + bagOrderId);
					priceProfit.put("profit", profitR.getData());

					// 保存数据
					returnPriceProfit.put(asgo, priceProfit);
				}
			} catch (Exception e) {
				log.error("异常 Exception: ", e);
			}
		}
		return returnPriceProfit;
	}
}
