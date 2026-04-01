package org.trade.listener.job;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.constant.RabbitMqConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springblade.common.constant.RedisKey;
import org.trade.listener.service.IOrderService;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 跟单定时任务监听
 */
@Slf4j
@Component
public class SocialJobHandler {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IOrderService orderService;
	@Autowired
	private RabbitTemplate rabbitTemplate;

	/**
	 * 定时监听跟单止盈止损
	 */
	@XxlJob("followStopProfitLoss")
	public ReturnT<String> followStopProfitLoss(String param) throws Exception {
		// 获取所有跟单用户信息
		Map<Object, Object> entries = bladeRedis.getHashOps().entries(RedisKey.FOLLOW_ACCOUNT_INFO);

		// 监听跟单用户是否超出止盈止损
		for (Object objKey : entries.keySet()) {
			try {
				Object followAccountObj = entries.get(objKey);
				Long accountId = Long.valueOf(objKey.toString());
				JSONObject followAccountJson = JSON.parseObject(followAccountObj.toString());
				// 计算交易账号止盈止损
				BigDecimal accountProfit = orderService.getAccountProfit(accountId);
				if (followAccountJson.containsKey("profit")) {
					BigDecimal profit = accountProfit.add(followAccountJson.getBigDecimal("profit"));
					if (followAccountJson.containsKey("takeProfit") && followAccountJson.getBigDecimal("takeProfit").compareTo(BigDecimal.ZERO) > 0) {
						// 【止盈】 盈亏 > 止盈值，发送跟单止盈通知
						if (profit.compareTo(followAccountJson.getBigDecimal("takeProfit")) > 0) {
							JSONObject stopProfitLoss = new JSONObject();
							stopProfitLoss.put("accountId", accountId);
							stopProfitLoss.put("profit", profit);
							stopProfitLoss.put("type", "TAKE_PROFIT");
							rabbitTemplate.convertAndSend(RabbitMqConstant.FOLLOW_STOP_PROFIT_LOSS_QUEUE, JSON.toJSONString(stopProfitLoss));
							log.warn("{}, 跟单止盈：{}", accountId, JSON.toJSONString(stopProfitLoss));
						}
					}
					if (followAccountJson.containsKey("stopLoss") && followAccountJson.getBigDecimal("stopLoss").compareTo(BigDecimal.ZERO) > 0) {
						// 【止损】 盈亏 < 止损值(取负值)，发送跟单止损通知
						if (profit.compareTo(followAccountJson.getBigDecimal("stopLoss").negate()) < 0) {
							JSONObject stopProfitLoss = new JSONObject();
							stopProfitLoss.put("accountId", accountId);
							stopProfitLoss.put("profit", profit);
							stopProfitLoss.put("type", "STOP_LOSS");
							rabbitTemplate.convertAndSend(RabbitMqConstant.FOLLOW_STOP_PROFIT_LOSS_QUEUE, JSON.toJSONString(stopProfitLoss));
							log.warn("{}, 跟单止损：{}", accountId, JSON.toJSONString(stopProfitLoss));
						}
					}
				}
			} catch (NumberFormatException e) {
				log.error("异常 NumberFormatException: ", e);
			} catch (AmqpException e) {
				log.error("异常 AmqpException: ", e);
			}
		}
		return ReturnT.SUCCESS;
	}

}
