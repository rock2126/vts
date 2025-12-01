package org.springblade.plugin.email.model;

import com.sun.mail.imap.IMAPMessage;
import com.sun.mail.pop3.POP3Message;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import microsoft.exchange.webservices.data.core.service.item.EmailMessage;

/**
 * 邮件消息类型
 * @author Ricky
 * @since 2021/5/13 10:05
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailItem {
    private IMAPMessage imapMessage;
    private POP3Message pop3Message;
    private EmailMessage exchangeMessage;
}
