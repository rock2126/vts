package org.springblade.plugin.email.constant;

import org.springblade.core.launch.constant.AppConstant;

/**
 * Email常量类
 * @author Ricky
 * @since 2021/5/10 15:32
 */
public interface EmailConstant {

	/**
	 * EMAIL模块名称
	 */
	String APPLICATION_EMAIL_NAME = AppConstant.APPLICATION_NAME_PREFIX + "email";


	/**
	 * EMAIL缓存名
	 */
	String EMAIL_CACHE = "blade:email";

	/**
	 * UID缓存名
	 */
	String UID_KEY = "inbox:uid:";

	/**
	 * UID缓存名
	 */
	String BUCKET_EMAIL = "email";

	/**
	 * 邮件模版默认路径
	 */
	String MAIL_DEFAULT_PATH= "/data/temp";

	/**
	 * 邮件模版路径
	 */
	String MAIL_POLICY_PATH= "mail.policy.path";

	/**
	 * 模版后缀
	 */
	String FTL_FILE_TYPE = "ftl";
}
