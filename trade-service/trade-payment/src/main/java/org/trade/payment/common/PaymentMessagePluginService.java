package org.trade.payment.common;

import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.context.MessageSaveResult;
import org.trade.payment.entity.CallbackLogEntity;

/** 支付渠道的回调解析与处理接口。 */
public interface PaymentMessagePluginService extends IService<CallbackLogEntity> {
	MessageSaveResult parseAndSaveMessage(String messageType, String dataBody);

	void handle(CallbackLogEntity callbackLogEntity);
}
