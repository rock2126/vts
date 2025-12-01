package org.springblade.plugin.email.service;

import org.springblade.core.oss.OssTemplate;
import org.springblade.plugin.email.dto.EmailInboxDTO;
import org.springblade.plugin.email.model.MailConn;
import org.springblade.plugin.email.model.MailItem;

import java.util.List;

/**
 * 邮件接收处理接口
 * @author Ricky
 * @since 2021/5/18 10:51
 */
public interface IReceiverService {

	/**
	 * 初始化连接
	 */
	MailConn initConn();

	/**
	 * 获取同步邮件列表
	 *
	 * @param mailConn 连接类型
	 * @param existUidList 存在的邮件ID列表
	 * @param unread 是否未读
	 * @return
	 */
	List<MailItem> getAllMailItems(MailConn mailConn, List<String> existUidList, boolean unread);

	/**
	 * 邮件解析
	 * @param mailItem
	 * @return
	 */
	EmailInboxDTO parseEmail(MailItem mailItem, OssTemplate ossTemplate);

}
