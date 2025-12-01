package org.springblade.plugin.email.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.utils.Func;

/**
 * 服务器类型 枚举类
 * @author Ricky
 * @since 2021/5/11 17:44
 */
@Getter
@AllArgsConstructor
public enum ReceiveTypeEnum {

	/**
	 * POP3
	 */
	POP3("pop3", 1),

	/**
	 * IMAP
	 */
	IMAP("imap", 2),


	/**
	 * EXCHANGE
	 */
	EXCHANGE("Exchange", 3),

	/**
	 * SMTP
	 */
	SMTP("smtp", 4),
	;

	/**
	 * 名称
	 */
	final String name;

	/**
	 * 类型
	 */
	final int type;

	/**
	 * 匹配枚举值
	 *
	 * @param name 名称
	 * @return ReceiveTypeEnum
	 */
	public static ReceiveTypeEnum match(String name) {
		if (name == null) {
			return null;
		}
		ReceiveTypeEnum[] values = ReceiveTypeEnum.values();
		for (ReceiveTypeEnum receiveTypeEnum : values) {
			if (receiveTypeEnum.name.equals(name)) {
				return receiveTypeEnum;
			}
		}
		return null;
	}

	/**
	 * 匹配枚举值
	 *
	 * @param type 类型
	 * @return ReceiveTypeEnum
	 */
	public static ReceiveTypeEnum match(int type) {
		if (Func.isEmpty(type)) {
			return null;
		}
		ReceiveTypeEnum[] values = ReceiveTypeEnum.values();
		for (ReceiveTypeEnum receiveTypeEnum : values) {
			if (Func.equals(receiveTypeEnum.type, type)) {
				return receiveTypeEnum;
			}
		}
		return null;
	}
}
