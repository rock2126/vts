package org.trade.activity.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

@Slf4j
public class SpringUtils implements ApplicationContextAware, ApplicationEventPublisherAware {

	//是否已正常初始化
	private static boolean inited = false;
	private static ApplicationContext context;
	private static ApplicationEventPublisher eventPublisher = null;

	@Override
	public void setApplicationContext(ApplicationContext context) throws BeansException {
		inited = true;
		SpringUtils.context = context;
		log.info("成功注入ApplicationContext");
	}

	@Override
	public void setApplicationEventPublisher(ApplicationEventPublisher eventPublisher) {
		inited = true;
		SpringUtils.eventPublisher = eventPublisher;
		log.info("成功注入ApplicationEventPublisher");
	}

	/**
	 * 获取bean对象
	 *
	 * @param <T>
	 * @param name
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> T getBean(String name) {
		return (T) context.getBean(name);
	}

	public static <T> T getBean(Class<T> clazz) {
		return context.getBean(clazz);
	}

	public static <T> T getBean(String name, Class<T> clazz) {
		return context.getBean(name, clazz);
	}

	public static String[] getBeanNamesForType(Class<?> type) {
		return context.getBeanNamesForType(type);
	}

	/**
	 * 获取属性
	 */
	public static String getProperty(String key) {
		if (!inited) {
			log.warn("SpringUtils未初始化");
			return "";
		}
		return context.getEnvironment().getProperty(key);
	}

	public static String getProperty(String key, String defaultValue) {
		if (!inited) {
			log.warn("SpringUtils未初始化");
			return defaultValue;
		}
		return context.getEnvironment().getProperty(key, defaultValue);
	}

	public static String[] getActiveProfiles() {
		return context.getEnvironment().getActiveProfiles();
	}



	public static ApplicationContext getContext() {
		return context;
	}

	/**
	 * 获取事件发布对象
	 *
	 * @return
	 */
	public static ApplicationEventPublisher getEventPublisher() {
		return eventPublisher;
	}

	public static boolean isInited() {
		return inited;
	}
}
