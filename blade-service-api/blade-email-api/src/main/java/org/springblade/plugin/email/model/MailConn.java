package org.springblade.plugin.email.model;

import com.sun.mail.imap.IMAPStore;
import com.sun.mail.pop3.POP3Store;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import microsoft.exchange.webservices.data.core.ExchangeService;

/**
 * 邮件接收服务器连接类型
 * @author Ricky
 * @since 2021/5/18 13:55
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MailConn {
	private POP3Store pop3Store;
	private IMAPStore imapStore;
	private ExchangeService exchangeService;
}
