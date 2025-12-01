package org.springblade.plugin.email.service.impl;

import lombok.AllArgsConstructor;
import microsoft.exchange.webservices.data.core.ExchangeService;
import microsoft.exchange.webservices.data.core.WebProxy;
import microsoft.exchange.webservices.data.core.enumeration.property.WellKnownFolderName;
import microsoft.exchange.webservices.data.core.enumeration.search.SortDirection;
import microsoft.exchange.webservices.data.core.service.folder.Folder;
import microsoft.exchange.webservices.data.core.service.item.EmailMessage;
import microsoft.exchange.webservices.data.core.service.item.Item;
import microsoft.exchange.webservices.data.core.service.schema.ItemSchema;
import microsoft.exchange.webservices.data.credential.ExchangeCredentials;
import microsoft.exchange.webservices.data.credential.WebCredentials;
import microsoft.exchange.webservices.data.credential.WebProxyCredentials;
import microsoft.exchange.webservices.data.search.FindItemsResults;
import microsoft.exchange.webservices.data.search.ItemView;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.model.MailConn;
import org.springblade.plugin.email.model.MailItem;
import org.springblade.plugin.email.props.EmailProperties;
import org.springblade.plugin.email.service.IReceiverService;
import org.springblade.plugin.email.utils.MailItemParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Exchange服务处理类
 * @author Ricky
 * @since 2021/5/18 10:51
 */
@AllArgsConstructor
public class ExchangeReceiverService implements IReceiverService {

    /**
     * 每次同步邮件封数
     */
    private static final int MAX_SYNC_SIZE = 50;

	private final EmailProperties emailProperties;

	@Override
	public MailConn initConn() {
		ExchangeService service = new ExchangeService();
		//设置相关代理
		if (emailProperties.isProxy()) {
			WebProxy webProxy = new WebProxy(emailProperties.getHost(), emailProperties.getProxyPort(),
				new WebProxyCredentials(emailProperties.getProxyUserName(), emailProperties.getProxyPassword(), StringPool.EMPTY));
			service.setWebProxy(webProxy);
		}
		//用户认证信息
		ExchangeCredentials credentials = new WebCredentials(emailProperties.getUserName(), emailProperties.getPassword());
		service.setCredentials(credentials);
		service.setTimeout(600000);
		try {
			if (emailProperties.isEnableSsl()) {
				service.autodiscoverUrl(emailProperties.getUserName(), redirectionUrl -> redirectionUrl.toLowerCase().startsWith("https://"));
			} else {
				service.autodiscoverUrl(emailProperties.getUserName());
			}
			emailProperties.setHost(service.getUrl().getHost());
			return MailConn.builder().exchangeService(service).build();
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceException(e.getMessage());
		}
	}

	@Override
	public List<MailItem> getAllMailItems(MailConn mailConn, List<String> existUidList, boolean unread){
		ExchangeService exchangeService = mailConn.getExchangeService();
		try {
			Folder inbox = Folder.bind(exchangeService, WellKnownFolderName.Inbox);
			int pageSize = inbox.getTotalCount() > MAX_SYNC_SIZE ? MAX_SYNC_SIZE : inbox.getTotalCount();
			ItemView itemView = new ItemView(pageSize);
			//按照时间顺序收取
			itemView.getOrderBy().add(ItemSchema.DateTimeReceived, SortDirection.Descending);
			FindItemsResults<Item> items = exchangeService.findItems(inbox.getId(), itemView);
			List<MailItem> mailItems = new ArrayList<>();
			for (Item item : items.getItems()) {
				//String tempUid = emailProperties.getMailId() + StringPool.PIPE + WellKnownFolderName.Inbox + StringPool.PIPE +  item.getId().getUniqueId();
				String tempUid = Func.md5Hex(StringUtil.builder().append(emailProperties.getMailId()).append(StringPool.PIPE)
					.append(WellKnownFolderName.Inbox).append(StringPool.PIPE)
					.append(item.getId().getUniqueId()).toString());
				if (!existUidList.contains(tempUid)) {
					EmailMessage message = (EmailMessage) item;
					mailItems.add(MailItem.builder().exchangeMessage(message).build());
				}
			}

			return mailItems;
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceException(StringUtil.format("Exchange协议获取邮件列表异常，异常信息为：[{}]", e.getMessage()));

		}
	}

    @Override
    public EmailInboxDTO parseEmail(MailItem mailItem, OssTemplate ossTemplate) {
		return MailItemParser.parseMail(mailItem, emailProperties.getMailId(), ossTemplate);
    }


}
