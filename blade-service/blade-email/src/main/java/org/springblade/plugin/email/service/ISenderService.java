package org.springblade.plugin.email.service;

import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.model.StrategyRequest;
import org.springblade.plugin.email.model.TemplateRequest;

/**
 * 邮件发送服务
 * @author Ricky
 * @since 2021/5/10 22:22
 */
public interface ISenderService {


	/**
	 * 发送邮件
	 */
	boolean sendMail(MailRequest mailRequest);


	/**
	 * 策略发送邮件
	 */
	boolean sendEmailByStrategy(StrategyRequest strategyRequest);

}
