package org.springblade.common.utils;

import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Locale;

/**
 * 国际化工具类型
 */
public class I18nUtil {

	/**
	 * 根据key获取国际化对应文本
	 * @param key
	 * @return
	 */
	public static String language(String key) {
		return language(key, (Object[]) null);
	}

	/**
     * 根据key获取国际化对应文本
	 * @param key
     * @param args
     * @return
     */
	public static String language(String key, Object ...args) {
		// 获取 messageSource
		MessageSource messageSource = SpringUtil.getBean("messageSource");
		// 国际化并返回
		return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
	}

	/**
	 * 根据key获取国际化对应文本
	 * @param key
	 * @param locale
	 * @param args
	 * @return
	 */
	public static String languageLocale(String key, Locale locale, Object ...args) {
		// 获取 messageSource
		MessageSource messageSource = SpringUtil.getBean("messageSource");
		// 国际化并返回
		return messageSource.getMessage(key, args, locale);
	}

	/**
	 * 根据key获取国际化对应文本
	 * @param key
	 * @param language
	 * @param args
	 * @return
	 */
	public static String languageStr(String key, String language, Object ...args) {
		// 获取 messageSource
		MessageSource messageSource = SpringUtil.getBean("messageSource");
		// 国际化并返回
		return messageSource.getMessage(key, args, Locale.forLanguageTag(language));
	}
}
