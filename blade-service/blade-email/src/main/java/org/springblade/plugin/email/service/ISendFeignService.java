package org.springblade.plugin.email.service;

import org.springblade.plugin.email.vo.TemplateEmailVO;

/**
 * 邮件发送服务 [Feign]
 */
public interface ISendFeignService {

	/**
	 * 发送模板邮件
	 * @param templateEmailVO
	 * @return
	 */
	Boolean sendTemplateEmail(TemplateEmailVO templateEmailVO);


}
