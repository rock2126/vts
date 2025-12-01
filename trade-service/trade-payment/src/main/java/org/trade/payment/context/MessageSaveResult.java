package org.trade.payment.context;

import lombok.Data;
import org.trade.payment.entity.CallbackLogEntity;


@Data
public class MessageSaveResult {
	/**
	 * 是否解析入库成功
	 */
	private boolean success;

	/**
	 * 给外部系统的响应。由的系统需要响应SUCCESS，有的外部系统需要响应json格式的code和msg,由外部系统来确定
	 */
	private String response;

	/**
	 * 日志对象
	 */
	private CallbackLogEntity callbackLogEntity;

}
