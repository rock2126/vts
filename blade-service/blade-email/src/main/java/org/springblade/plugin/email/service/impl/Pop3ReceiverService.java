package org.springblade.plugin.email.service.impl;

import com.sun.mail.pop3.POP3Folder;
import com.sun.mail.pop3.POP3Message;
import com.sun.mail.pop3.POP3Store;
import lombok.AllArgsConstructor;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.enums.ProxyTypeEnum;
import org.springblade.plugin.email.model.MailConn;
import org.springblade.plugin.email.model.MailItem;
import org.springblade.plugin.email.props.EmailProperties;
import org.springblade.plugin.email.service.IReceiverService;
import org.springblade.plugin.email.utils.MailItemParser;

import javax.mail.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * POP3服务处理类
 * @author Ricky
 * @since 2021/5/18 10:51
 */
@AllArgsConstructor
public class Pop3ReceiverService implements IReceiverService {

	/**
	 *  邮件初始化连接属性
	 */
	private static final String MAIL_PROP_HOST = "mail.pop3.host";
	private static final String MAIL_PROP_PORT = "mail.pop3.port";
	private static final String MAIL_PROP_AUTH = "mail.pop3.auth";
	private static final String MAIL_PROP_SSL_ENABLE = "mail.pop3.ssl.enable";
	private static final String MAIL_PROP_SOCKS_PROXY_HOST = "mail.pop3.socks.host";
	private static final String MAIL_PROP_SOCKS_PROXY_PORT = "mail.pop3.socks.port";
	private static final String MAIL_PROP_HTTP_PROXY_HOST = "mail.pop3.proxy.host";
	private static final String MAIL_PROP_HTTP_PROXY_PORT = "mail.pop3.proxy.port";
	private static final String MAIL_PROP_HTTP_PROXY_USER = "mail.pop3.proxy.user";
	private static final String MAIL_PROP_HTTP_PROXY_PASSWORD = "mail.pop3.proxy.password";

	/**
	 * 每次同步邮件封数
	 */
	private static final int MAX_SYNC_SIZE = 50;
	/**
	 * 收件箱
	 */
	private static final String INBOX = "INBOX";
	private static final String POP3 = "pop3";

	private final EmailProperties emailProperties;

	@Override
	public MailConn initConn() {
		//设置相关Properties值
		Properties properties = new Properties();
		properties.put(MAIL_PROP_HOST, emailProperties.getHost());
		properties.put(MAIL_PROP_PORT, emailProperties.getPort());
		properties.put(MAIL_PROP_SSL_ENABLE, emailProperties.isEnableSsl());
		properties.put(MAIL_PROP_AUTH, true);
		//设置相关代理
		if (Func.isNotEmpty(emailProperties.getProxyType()) && emailProperties.isProxy()) {
			if (Func.equals(emailProperties.getProxyType(), (ProxyTypeEnum.HTTP))) {
				properties.put(MAIL_PROP_HTTP_PROXY_HOST, emailProperties.getProxyHost());
				properties.put(MAIL_PROP_HTTP_PROXY_PORT, emailProperties.getProxyPort());
				properties.put(MAIL_PROP_HTTP_PROXY_USER, emailProperties.getProxyUserName());
				properties.put(MAIL_PROP_HTTP_PROXY_PASSWORD, emailProperties.getProxyPassword());
			} else if (Func.equals(emailProperties.getProxyType(), (ProxyTypeEnum.SOCKS))) {
				properties.put(MAIL_PROP_SOCKS_PROXY_HOST, emailProperties.getSocksProxyHost());
				properties.put(MAIL_PROP_SOCKS_PROXY_PORT, emailProperties.getSocksProxyPort());
			}
		}
		//创建Session对象
		Session session = Session.getInstance(properties);
		try {
			//获取连接
			Store store = session.getStore(POP3);
			store.connect(emailProperties.getUserName(), emailProperties.getPassword());
			return MailConn.builder().pop3Store((POP3Store) store).build();
		} catch (NoSuchProviderException e) {
			e.printStackTrace();
			throw new ServiceException(e.getMessage());
		} catch (MessagingException e) {
			e.printStackTrace();
			throw new ServiceException(e.getMessage());
		}
	}

	@Override
	public List<MailItem> getAllMailItems(MailConn mailConn, List<String> existUidList, boolean unread) {
		POP3Store pop3Store = mailConn.getPop3Store();
		try {
			POP3Folder folder = (POP3Folder) pop3Store.getFolder(INBOX);
			folder.open(Folder.READ_ONLY);
			Message[] messages = folder.getMessages();
			List<MailItem> mailItems = new ArrayList<>();
			for (int i = messages.length - 1; i >= 0; i--) {
				//String tempUid = emailProperties.getMailId() + StringPool.PIPE + folder.getName() + StringPool.PIPE + folder.getUID(messages[i]);
				String tempUid = Func.md5Hex(StringUtil.builder().append(emailProperties.getMailId()).append(StringPool.PIPE)
					.append(folder.getName()).append(StringPool.PIPE)
					.append(folder.getUID(messages[i])).toString());
				if (!existUidList.contains(tempUid)) {
					POP3Message pop3Message = (POP3Message) messages[i];
					mailItems.add(MailItem.builder().pop3Message(pop3Message).build());
				}
				if (mailItems.size() == MAX_SYNC_SIZE) {
					break;
				}
			}
			return mailItems;
		} catch (MessagingException e) {
			e.printStackTrace();
			throw new ServiceException(StringUtil.format("POP3协议获取邮件列表异常，异常信息为：[{}]", e.getMessage()));
		}
	}

	@Override
	public EmailInboxDTO parseEmail(MailItem mailItem, OssTemplate ossTemplate) {
		return MailItemParser.parseMail(mailItem, emailProperties.getMailId(), ossTemplate);
	}

}
