package org.springblade.plugin.email.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springblade.core.tool.api.IResultCode;

import javax.servlet.http.HttpServletResponse;

/**
 *
 * @author Ricky
 * @since 2021/5/11 10:58
 */
@Getter
@AllArgsConstructor
public enum MailResultCode implements IResultCode {


	/**
	 * 收件人数超过限制
	 */
	TOO_LENGTH_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "收件人数超过限制：100人"),

	/**
	 * 收件人地址格式错误
	 */
	TOO_FORMAT_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "收件人地址格式错误"),

	/**
	 * 抄送人数超过限制
	 */
	CC_LENGTH_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "抄送人数超过限制：100人"),

	/**
	 * 抄送人地址格式错误
	 */
	CC_FORMAT_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "抄送人地址格式错误"),

	/**
	 * 密送人数超过限制
	 */
	BCC_LENGTH_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "密送人数超过限制：100人"),

	/**
	 * 密送人地址格式错误
	 */
	BCC_FORMAT_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "密送人地址格式错误"),

	/**
	 * 邮件内容长度超过限制
	 */
	CONTENT_LENGTH_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "邮件内容长度超过限制"),

	/**
	 * 策略Code配置不存在
	 */
	STRATEGY_CODE_VALID_ERROR(HttpServletResponse.SC_BAD_REQUEST, "策略Code配置不存在"),
	;


	/**
	 * code编码
	 */
	final int code;
	/**
	 * 中文信息描述
	 */
	final String message;
}
