package org.springblade.core.plugin.mqtt.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 自定义服务类注解
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CustomServiceRule {
	/**
	 * 是否正则匹配
	 *
	 * @return
	 */
	boolean isRegex() default false;

	/**
	 * 主题名称
	 *
	 * @return
	 */
	String topic();
}
