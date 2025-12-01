package org.springblade.plugin.email.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 邮箱协议枚举类
 * @author Ricky
 * @since 2021/5/13 10:05
 */
@Getter
@AllArgsConstructor
public enum ProtocolEnum {
	/**
	 * SMTP
	 */
	SMTP("smtp"),

	/**
	 * POP3
	 */
	POP3("pop3"),

	/**
	 * IMAP
	 */
	IMAP("imap"),

	/**
	 * EXCHANGE
	 */
	EXCHANGE("Exchange"),
	;

	/**
	 * 名称
	 */
	final String name;
}
