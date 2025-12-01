package org.trade.listener.service;

import org.springframework.scheduling.annotation.Async;
import org.trade.core.dto.BagOrderStopOutDTO;
import org.trade.listener.param.MarginListenerParams;

import java.math.BigDecimal;

/**
 * 发送消息 服务类
 */
public interface ISendMessageService {


	/**
	 * 强平监听提醒
	 * @param marginListenerParams
	 */
	void msgMarginListenerPush(MarginListenerParams marginListenerParams);

	/**
	 * 全仓保证金监听
	 * @param clientId
	 */
	void msgMarginPush(BigDecimal marginRatio,Long clientId,Long accountId);


	/**
	 * 逐仓保证金监听
	 * @param marginRatio
	 * @param accountId
	 * @param clientId
	 * @param orderId
	 */
	void msgMarginOrderPush(BigDecimal marginRatio, Long accountId, Long clientId, Long orderId);



}
