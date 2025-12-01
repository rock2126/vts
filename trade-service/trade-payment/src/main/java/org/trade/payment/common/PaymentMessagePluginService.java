package org.trade.payment.common;


import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.payment.context.MessageSaveResult;
import org.trade.payment.entity.CallbackLogEntity;
import org.trade.payment.entity.ChannelConfigEntity;

/**
 * 回调通知插件服务,实现不同的策略接口
 *
 * @author sam.c
 */
public interface PaymentMessagePluginService  extends IService<CallbackLogEntity> {
	/**
	 * 解析并保存消息通知
	 *
	 * @param dataBody
	 * @return
	 */
	MessageSaveResult parseAndSaveMessage(String messageType, String dataBody);

	/**
	 * 处理回调通知
	 *
	 * @param callbackLogEntity
	 */
	void handle(CallbackLogEntity callbackLogEntity);
}
