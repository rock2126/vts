package org.springblade.plugin.email.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailInbox;

/**
 * 收件箱 数据传输对象实体类
 * @author Ricky
 * @since 2021/5/21 10:14
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmailInboxDTO extends EmailInbox {
	private static final long serialVersionUID = 1L;

}
