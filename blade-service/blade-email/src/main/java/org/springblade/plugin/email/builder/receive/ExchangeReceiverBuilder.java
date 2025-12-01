package org.springblade.plugin.email.builder.receive;

import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.props.EmailProperties;
import org.springblade.plugin.email.service.IReceiverService;
import org.springblade.plugin.email.service.impl.ExchangeReceiverService;

/**
 * Exchange
 * @author Ricky
 * @since 2021/5/18 15:25
 */
public class ExchangeReceiverBuilder {
	public static IReceiverService build(EmailConfig mailConfig){
		EmailProperties emailProperties = new EmailProperties();
		emailProperties.setMailId(mailConfig.getId());
		emailProperties.setUserName(mailConfig.getUserName());
		emailProperties.setPassword(mailConfig.getPassword());
		emailProperties.setHost(mailConfig.getReceiveHost());
		emailProperties.setPort(mailConfig.getReceivePort());
		emailProperties.setTimeout(mailConfig.getTimeout());
		emailProperties.setEnableSsl(mailConfig.getReceiveSsl() == 2);
		return new ExchangeReceiverService(emailProperties);
	}
}
