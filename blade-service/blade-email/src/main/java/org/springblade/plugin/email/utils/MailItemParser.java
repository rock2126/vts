package org.springblade.plugin.email.utils;

import com.sun.mail.imap.IMAPFolder;
import com.sun.mail.imap.IMAPMessage;
import com.sun.mail.pop3.POP3Folder;
import com.sun.mail.pop3.POP3Message;
import lombok.SneakyThrows;
import microsoft.exchange.webservices.data.core.PropertySet;
import microsoft.exchange.webservices.data.core.enumeration.property.WellKnownFolderName;
import microsoft.exchange.webservices.data.core.exception.service.local.ServiceLocalException;
import microsoft.exchange.webservices.data.core.service.item.EmailMessage;
import microsoft.exchange.webservices.data.core.service.item.Item;
import microsoft.exchange.webservices.data.core.service.schema.EmailMessageSchema;
import microsoft.exchange.webservices.data.core.service.schema.ItemSchema;
import microsoft.exchange.webservices.data.property.complex.*;
import org.apache.commons.mail.util.MimeMessageParser;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.oss.model.BladeFile;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.IoUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.model.ComAddressee;
import org.springblade.plugin.email.model.ComAttach;
import org.springblade.plugin.email.model.MailItem;

import javax.activation.DataSource;
import javax.mail.Address;
import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeUtility;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.*;

import static org.springblade.plugin.email.constant.EmailConstant.BUCKET_EMAIL;

/**
 * 邮件解析处理类
 * @author Ricky
 * @since 2021/5/18 10:51
 */
public class MailItemParser {
	private static final String CID_PATTERN = "cid:";
    /**
     * 邮件解析
     */
    @SneakyThrows
    public static EmailInboxDTO parseMail(MailItem mailItem, Long mailId, OssTemplate ossTemplate){
		EmailInboxDTO emailInbox = null;
        if (mailItem.getPop3Message() != null) {
            POP3Message pop3Message = mailItem.getPop3Message();
			MimeMessageParser parser = new MimeMessageParser(pop3Message).parse();
			emailInbox = parseMimeMessage(pop3Message, parser, mailId);
			if (parser.hasAttachments()){
				parseComAttachment(parser, emailInbox, ossTemplate);
			}
        } else if (mailItem.getImapMessage() != null) {
            IMAPMessage imapMessage = mailItem.getImapMessage();
			MimeMessageParser parser = new MimeMessageParser(imapMessage).parse();
			emailInbox = parseMimeMessage(imapMessage, parser, mailId);
			if (parser.hasAttachments()){
				parseComAttachment(parser, emailInbox, ossTemplate);
			}
        } else if (mailItem.getExchangeMessage() != null) {
			emailInbox = parseExchangeMail(mailItem.getExchangeMessage(), mailId);
			if(mailItem.getExchangeMessage().getHasAttachments()){
				parseExchangeAttachment(mailItem.getExchangeMessage(), emailInbox, ossTemplate);
			}
        }
        return emailInbox;
    }

	/**
	 * 邮件附件解析
	 */
	public static void parseComAttachment(MimeMessageParser parser, EmailInboxDTO emailInbox, OssTemplate ossTemplate) {
		try {
			List<ComAttach> attachInfos = new ArrayList<>();
			Collection<String> contentIds = parser.getContentIds();
			HashSet<Integer> index = buildCidIndex(emailInbox.getContent());
			Set<String> cidFile = new HashSet<>();
			for (String cid : contentIds) {
				DataSource attachmentByCid = parser.findAttachmentByCid(cid);
				BladeFile bladeFile = ossTemplate.putFile(BUCKET_EMAIL, attachmentByCid.getName(), attachmentByCid.getInputStream());
				if (replaceCid(index, emailInbox, cid, bladeFile.getLink())){
					cidFile.add(attachmentByCid.getName());
				}
			}

			for(DataSource dataSource: parser.getAttachmentList()){
				if (cidFile.contains(dataSource.getName())) {
					continue;
				}
				BladeFile bladeFile = ossTemplate.putFile(BUCKET_EMAIL, dataSource.getName(), dataSource.getInputStream());
				attachInfos.add(ComAttach.builder().label(dataSource.getName()).value(bladeFile.getLink()).build());
			}
			if (Func.isNotEmpty(attachInfos)){
				emailInbox.setAttachInfo(JsonUtil.toJson(attachInfos));
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new ServiceException(e.getMessage());
		}
	}

	/**
	 * Exchange附件解析
	 */
	@SneakyThrows
	public static void parseExchangeAttachment(EmailMessage exchangeMessage, EmailInboxDTO emailInbox, OssTemplate ossTemplate) {
		exchangeMessage.load(new PropertySet(EmailMessageSchema.MimeContent, EmailMessageSchema.AllowedResponseActions, EmailMessageSchema.Attachments));
		AttachmentCollection attachments = exchangeMessage.getAttachments();
		List<Attachment> items = attachments.getItems();
		List<ComAttach> attachInfos = new ArrayList<>();

		HashSet<Integer> index = buildCidIndex(emailInbox.getContent());

		for (Attachment attachment : items) {
			InputStream inputStream = IoUtil.emptyInput();

			if (attachment instanceof FileAttachment) {
				FileAttachment fileAttachment = ((FileAttachment) attachment);
				fileAttachment.load();
				inputStream = new ByteArrayInputStream(fileAttachment.getContent());
			} else if (attachment instanceof ItemAttachment) {
				ItemAttachment itemAttachment = (ItemAttachment) attachment;
				itemAttachment.load(ItemSchema.MimeContent);
				Item item = itemAttachment.getItem();
				item.load();
				inputStream = new ByteArrayInputStream(item.getMimeContent().getContent());
			}
			BladeFile bladeFile = ossTemplate.putFile(BUCKET_EMAIL, attachment.getName(), inputStream);
			if (!replaceCid(index, emailInbox, attachment.getContentId(), bladeFile.getLink())){
				attachInfos.add(ComAttach.builder().label(attachment.getName()).value(bladeFile.getLink()).build());
			}
		}
		if (Func.isNotEmpty(attachInfos)){
			emailInbox.setAttachInfo(JsonUtil.toJson(attachInfos));
		}
	}

    /**
     * 邮件内容解析
     */
    public static EmailInboxDTO parseMimeMessage(MimeMessage mimeMessage, MimeMessageParser parser, Long mailId){
        try {
            javax.mail.Folder folder = mimeMessage.getFolder();
            String uid;
            //组装uid
            if (mimeMessage instanceof IMAPMessage) {

				//uid = mailId + StringPool.PIPE + folder.getName() + StringPool.PIPE + ((IMAPFolder) folder).getUID(mimeMessage);
				uid = Func.md5Hex(StringUtil.builder().append(mailId).append(StringPool.PIPE)
					.append(folder.getName()).append(StringPool.PIPE)
					.append(((IMAPFolder) folder).getUID(mimeMessage)).toString());
                //uid = mailId + StringPool.PIPE + folder.getName() + StringPool.PIPE + ((IMAPFolder) folder).getUID(mimeMessage);
            } else {
				//uid = mailId + StringPool.PIPE + folder.getName() + StringPool.PIPE + ((POP3Folder) folder).getUID(mimeMessage);
				uid = Func.md5Hex(StringUtil.builder().append(mailId).append(StringPool.PIPE)
					.append(folder.getName()).append(StringPool.PIPE)
					.append(((POP3Folder) folder).getUID(mimeMessage)).toString());
                //uid = mailId + StringPool.PIPE + ((POP3Folder) folder).getUID(mimeMessage);
            }
            if (Func.isEmpty(uid)) {
                throw new ServiceException("获取邮件UID异常");
            }
            String subject = parser.getSubject();
			// 获取Html内容 getHtmlContent
			// 获取纯文本邮件内容 getPlainContent
			String body = parser.hasHtmlContent() ? parser.getHtmlContent() : parser.getPlainContent();
			EmailInboxDTO emailInbox = new EmailInboxDTO();
			emailInbox.setSubject(Func.isEmpty(subject) ? "<无主题>" : MimeUtility.decodeText(subject));
			emailInbox.setContent(Func.isEmpty(body) ? StringPool.EMPTY : MimeUtility.decodeText(body));
			emailInbox.setFromUser(getFromUser(mimeMessage));
			emailInbox.setToUser(getMimeMessageAddressJson(parser.getTo()));
			emailInbox.setCcUser(getMimeMessageAddressJson(parser.getCc()));
			emailInbox.setSendTime(Func.isNotEmpty(mimeMessage.getSentDate()) ? mimeMessage.getSentDate() : mimeMessage.getReceivedDate());
			emailInbox.setUId(uid);
            return emailInbox;
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(e.getMessage());
        }
    }


	/**
	 * 格式化发件人邮件地址
	 */
	private static String getFromUser(MimeMessage msg) throws MessagingException {
		InternetAddress[] iAddress = (InternetAddress[]) msg.getFrom();
		String address = iAddress[0].getAddress();
		String name = iAddress[0].getPersonal();
		String personal = Func.isNotEmpty(name) ? name : Func.split(address, StringPool.AT)[0];
		ComAddressee addressee = ComAddressee.builder()
			.name(personal).email(address).build();
		if (Func.isEmpty(addressee)){
			return StringPool.EMPTY;
		}else {
			return JsonUtil.toJson(addressee);
		}
	}

    /**
     * 格式化收件人邮件地址
     */
    @SneakyThrows
    public static String getMimeMessageAddressJson(List<Address> addressList) {
        List<ComAddressee> addressees = new ArrayList<>();
        for (int i = 0; i < addressList.size(); i++) {
            InternetAddress internetAddress = (InternetAddress) addressList.get(i);
			String address = internetAddress.getAddress();
			String personal = internetAddress.getPersonal();
            ComAddressee comAddressee = ComAddressee.builder()
                    .name(Func.isNotEmpty(personal) ? MimeUtility.decodeText(personal) : Func.split(address, StringPool.AT)[0])
                    .email(address)
                    .build();
			addressees.add(comAddressee);
        }
        if (Func.isEmpty(addressees)){
        	return StringPool.EMPTY;
		}else {
			return JsonUtil.toJson(addressees);
		}
    }

    /**
     * Exchange邮件内容解析
     */
    public static EmailInboxDTO parseExchangeMail(EmailMessage message, Long mailId) {
        try {
            message.load();
            String subject = message.getSubject();
            String body = message.getBody().toString();
			EmailInboxDTO emailInbox = new EmailInboxDTO();
			emailInbox.setSubject(Func.isEmpty(subject) ? "<无主题>" : MimeUtility.decodeText(subject));
			emailInbox.setContent(Func.isEmpty(body) ? StringPool.EMPTY : MimeUtility.decodeText(body));
			emailInbox.setFromUser(getFromUser(message.getFrom()));
			emailInbox.setToUser(getExchangeAddressJson(message.getToRecipients()));
			emailInbox.setCcUser(getExchangeAddressJson(message.getCcRecipients()));
			emailInbox.setSendTime(Func.isNotEmpty(message.getDateTimeSent()) ? message.getDateTimeSent() : message.getDateTimeReceived());
			//String uid = mailId + StringPool.PIPE + WellKnownFolderName.Inbox + StringPool.PIPE + message.getId().getUniqueId();
			String uid = Func.md5Hex(StringUtil.builder().append(mailId).append(StringPool.PIPE)
				.append(WellKnownFolderName.Inbox).append(StringPool.PIPE)
				.append(message.getId().getUniqueId()).toString());
			//emailInbox.setUId(mailId + StringPool.SLASH + message.getId().getUniqueId());
			emailInbox.setUId(uid);
			return emailInbox;
        } catch (ServiceLocalException e) {
            e.printStackTrace();
			throw new ServiceException(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
			throw new ServiceException(e.getMessage());
        }
    }

	/**
	 * Exchange格式化发件人邮件地址
	 */
	private static String getFromUser(EmailAddress emailAddress){
		String address = emailAddress.getAddress();
		String personal = Func.isNotEmpty(emailAddress.getName()) ? emailAddress.getName() : Func.split(address, StringPool.AT)[0];
		ComAddressee addressee = ComAddressee.builder()
			.name(personal).email(address).build();
		if (Func.isEmpty(addressee)){
			return StringPool.EMPTY;
		}else {
			return JsonUtil.toJson(addressee);
		}
	}

    /**
     * Exchange邮件地址解析
     */
    @SneakyThrows
    public static String getExchangeAddressJson(EmailAddressCollection addressCollection) {
        List<EmailAddress> items = addressCollection.getItems();
        List<ComAddressee> addressees = new ArrayList<>();
        for (EmailAddress emailAddress : items) {
			ComAddressee addressee = ComAddressee.builder()
				.email(emailAddress.getAddress())
				.name(Func.isNotEmpty(emailAddress.getName()) ? MimeUtility.decodeText(emailAddress.getName()) : emailAddress.getAddress())
				.build();
			addressees.add(addressee);
        }
		if (Func.isEmpty(addressees)){
			return StringPool.EMPTY;
		}else {
			return JsonUtil.toJson(addressees);
		}
    }

	/**
	 * 创建cid的索引
	 */
	private static HashSet<Integer> buildCidIndex(String html)
	{
		HashSet<Integer> index = new HashSet<>();
		int pos = html.indexOf(CID_PATTERN);
		while (pos > 0)
		{
			int start = pos + CID_PATTERN.length();
			index.add(start);
			pos = html.indexOf(CID_PATTERN, start);
		}
		return index;
	}

	private static void adjustIndex(HashSet<Integer> index, int oldPos, int byHowMuch)
	{
		List<Integer> oldIndex = new ArrayList<>(index);
		index.clear();
		for (Integer pos : oldIndex)
		{
			if (pos < oldPos){
				index.add(pos);
			} else {
				index.add(pos + byHowMuch);
			}
		}
	}

	private static boolean replaceCid(HashSet<Integer> index, EmailInboxDTO emailInbox, String cid, String path)
	{
		int posToRemove = -1;
		for (Integer pos : index)
		{
			if (Func.isNotEmpty(cid) && pos + cid.length() < emailInbox.getContent().length() && Func.equals(emailInbox.getContent().substring(pos, pos + cid.length()), cid))
			{
				StringBuilder sb = new StringBuilder();
				sb.append(emailInbox.getContent(), 0, pos- CID_PATTERN.length());
				sb.append(path);
				sb.append(emailInbox.getContent().substring(pos + cid.length()));
				emailInbox.setContent(sb.toString());
				posToRemove = pos;
				break;
			}
		}

		if (posToRemove > 0){
			index.remove(posToRemove);
			adjustIndex(index, posToRemove, path.length() - (CID_PATTERN.length() + cid.length()));
			return true;
		}

		return false;
	}

}
