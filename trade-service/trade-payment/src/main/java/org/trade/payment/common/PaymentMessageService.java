package org.trade.payment.common;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.trade.payment.context.MessageSaveResult;
import org.trade.payment.enums.PaymentChannelCode;
import org.trade.payment.enums.callback.PaymentMessageType;
import org.trade.payment.util.ThreadPool;

import java.util.Map;

@Slf4j
@Service
public class PaymentMessageService {

	@Autowired
	private Map<String, PaymentMessagePluginService> paymentMessagePluginServiceMap;

	@Autowired
	private org.trade.payment.service.CallbackInboxService callbackInboxService;

	public MessageSaveResult dealMessage(PaymentChannelCode paymentChannelCode, PaymentMessageType paymentMessageType, String dataBody) {
		//1.查找回调通知处理插件
		PaymentMessagePluginService paymentMessagePluginService = paymentMessagePluginServiceMap.get(paymentChannelCode.getCode());
		//2.解析并保存
		MessageSaveResult messageSaveResult = paymentMessagePluginService.parseAndSaveMessage(paymentMessageType.getCode(), dataBody);
		// 3.处理通知
		if (messageSaveResult.isSuccess()) {
			//4.异步执行
			try {
                paymentMessagePluginService.handle(messageSaveResult.getCallbackLogEntity());
            } catch (RuntimeException e) {
                callbackInboxService.failed(messageSaveResult.getCallbackLogEntity().getId());
                throw e;
            }
		}
		return messageSaveResult;
	}

}
