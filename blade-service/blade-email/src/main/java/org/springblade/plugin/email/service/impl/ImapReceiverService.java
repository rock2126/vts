package org.springblade.plugin.email.service.impl;

import com.sun.mail.imap.IMAPFolder;
import com.sun.mail.imap.IMAPMessage;
import com.sun.mail.imap.IMAPStore;
import lombok.AllArgsConstructor;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.ProxyTypeEnum;
import org.springblade.plugin.email.model.MailConn;
import org.springblade.plugin.email.model.MailItem;
import org.springblade.plugin.email.props.EmailProperties;
import org.springblade.plugin.email.service.IReceiverService;
import org.springblade.plugin.email.utils.MailItemParser;

import javax.mail.*;
import javax.mail.search.FlagTerm;
import java.util.*;

/**
 * IMAP服务处理类
 * @author Ricky
 * @since 2021/5/18 10:51
 */
@AllArgsConstructor
public class ImapReceiverService implements IReceiverService {

    /**
     *  邮件初始化连接属性
     */
    private static final String MAIL_PROP_HOST = "mail.imap.host";
    private static final String MAIL_PROP_PORT = "mail.imap.port";
	private static final String MAIL_PROP_AUTH = "mail.imap.auth";
    private static final String MAIL_PROP_SSL_ENABLE = "mail.imap.ssl.enable";
    private static final String MAIL_PROP_SOCKS_PROXY_HOST = "mail.imap.socks.host";
    private static final String MAIL_PROP_SOCKS_PROXY_PORT = "mail.imap.socks.port";
    private static final String MAIL_PROP_HTTP_PROXY_HOST = "mail.imap.proxy.host";
    private static final String MAIL_PROP_HTTP_PROXY_PORT = "mail.imap.proxy.port";
    private static final String MAIL_PROP_HTTP_PROXY_USER = "mail.imap.proxy.user";
    private static final String MAIL_PROP_HTTP_PROXY_PASSWORD = "mail.imap.proxy.password";
    private static final String MAIL_PROP_PARTIAL_FETCH = "mail.imap.partialfetch";


    /**
     * 每次同步邮件封数
     */
    private static final int MAX_SYNC_SIZE = 50;

	/**
	 * 收件箱
	 */
	private static final String INBOX = "INBOX";
    private static final String IMAP = "imap";
	private static final String IMAPS = "imaps";

	private final EmailProperties emailProperties;

	@Override
	public MailConn initConn(){
		//设置相关Properties值
		Properties properties = new Properties();
		properties.put(MAIL_PROP_HOST, emailProperties.getHost());
		properties.put(MAIL_PROP_PORT, emailProperties.getPort());
		properties.put(MAIL_PROP_SSL_ENABLE, emailProperties.isEnableSsl());
		properties.put(MAIL_PROP_PARTIAL_FETCH, Boolean.TRUE);
		properties.put(MAIL_PROP_AUTH, Boolean.FALSE);
		//设置相关代理
		if (emailProperties.isProxy() && emailProperties.getProxyType() != null) {
			if (Func.equals(emailProperties.getProxyType(), (ProxyTypeEnum.HTTP))) {
				properties.put(MAIL_PROP_HTTP_PROXY_HOST, emailProperties.getProxyHost());
				properties.put(MAIL_PROP_HTTP_PROXY_PORT, emailProperties.getProxyPort());
				properties.put(MAIL_PROP_HTTP_PROXY_USER, emailProperties.getProxyUserName());
				properties.put(MAIL_PROP_HTTP_PROXY_PASSWORD, emailProperties.getProxyPassword());
			}else if (Func.equals(emailProperties.getProxyType(), (ProxyTypeEnum.SOCKS))) {
				properties.put(MAIL_PROP_SOCKS_PROXY_HOST, emailProperties.getSocksProxyHost());
				properties.put(MAIL_PROP_SOCKS_PROXY_PORT, emailProperties.getSocksProxyPort());
			}
		}
		//创建Session对象
		Session session = Session.getInstance(properties);
		try {
			//获取连接
			Store store =session.getStore(Func.equals(emailProperties.isEnableSsl(), EnableStatusEnum.ENABLE.getNum())? IMAPS : IMAP);
			store.connect(emailProperties.getHost(), emailProperties.getPort(), emailProperties.getUserName(), emailProperties.getPassword());

			IMAPStore imapStore = (IMAPStore) store;
			// 网易163邮箱使用IMAP协议接收邮件时候，为了用户帐号信息安全，系统要求您的客户端表明相关“身份”信息才可以允许连接。
			// 官方链接：imap连接提示Unsafe Login，被阻止的收信行为 https://www.hmail163.com/content/?404.html
			if (emailProperties.getHost().equals("imap.163.com")) {
				Map<String, String> idMap = new HashMap<String, String>();
				idMap.put("name", "MT");
				idMap.put("version", "1.0.0");
				idMap.put("vendor", "MT-Client");
				idMap.put("support-email", emailProperties.getUserName());
				imapStore.id(idMap);
			}

			return MailConn.builder().imapStore(imapStore).build();
		} catch (NoSuchProviderException e) {
			e.printStackTrace();
			throw new ServiceException(StringUtil.format("初始化连接异常，异常信息为：[{}]", e.getMessage()));
		} catch (MessagingException e) {

			throw new ServiceException(StringUtil.format("初始化连接异常，异常信息为：[{}]", e.getMessage()));
		}
	}

    @Override
    public List<MailItem> getAllMailItems(MailConn mailConn, List<String> existUidList, boolean unread){
        IMAPStore imapStore = mailConn.getImapStore();

		try {
			IMAPFolder imapFolder = (IMAPFolder)imapStore.getFolder(INBOX);
			imapFolder.open(Folder.READ_ONLY);
			Message[] messages ;
			if (unread){
				messages = imapFolder.search(new FlagTerm(new Flags(Flags.Flag.SEEN), Boolean.FALSE));
			}else {
				messages = imapFolder.getMessages();
			}
			FetchProfile fp = new FetchProfile();
			fp.add(FetchProfile.Item.ENVELOPE);
			fp.add("X-mailer");
			imapFolder.fetch(messages, fp);
			List<MailItem> mailItems = new ArrayList<>();
			for (int j = messages.length - 1; j >= 0; j--) {
				//String tempUid = emailProperties.getMailId() + StringPool.PIPE + imapFolder.getName() + StringPool.PIPE +  imapFolder.getUID(messages[j]);
				String tempUid = Func.md5Hex(StringUtil.builder().append(emailProperties.getMailId()).append(StringPool.PIPE)
					.append(imapFolder.getName()).append(StringPool.PIPE)
					.append(imapFolder.getUID(messages[j])).toString());
				if (!existUidList.contains(tempUid)) {
					mailItems.add(MailItem.builder().imapMessage((IMAPMessage) messages[j]).build());
				}
				if (mailItems.size() == MAX_SYNC_SIZE) {
					break;
				}
			}
            return mailItems;
        } catch (MessagingException e) {
            e.printStackTrace();
            throw new ServiceException(StringUtil.format("IMAP协议获取邮件列表异常，异常信息为：[{}]", e.getMessage()));
        }
    }

	@Override
	public EmailInboxDTO parseEmail(MailItem mailItem, OssTemplate ossTemplate) {
		return MailItemParser.parseMail(mailItem, emailProperties.getMailId(), ossTemplate);
	}

}
