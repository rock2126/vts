package org.springblade.plugin.message.service;

import org.springblade.plugin.message.vo.TemplateMessageVO;

/**
 * 消息发送服务 [Feign]
 */
public interface ISendMessageService {

	/**
	 * 发送模板消息
	 * @param templateMessageVO
	 * @return
	 */
	Boolean sendTemplateMsg(TemplateMessageVO templateMessageVO);

}
