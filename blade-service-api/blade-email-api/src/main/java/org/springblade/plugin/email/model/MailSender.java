package org.springblade.plugin.email.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import microsoft.exchange.webservices.data.core.ExchangeService;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/**
 * 邮件发送类型
 * @author Ricky
 * @since 2021/5/26 13:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailSender {
	private JavaMailSenderImpl javaMailSender;
	private ExchangeService exchangeService;
}
