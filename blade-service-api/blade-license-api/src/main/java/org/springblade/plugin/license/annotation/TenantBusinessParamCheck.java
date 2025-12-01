package org.springblade.plugin.license.annotation;

import java.lang.annotation.*;

/**
 * 业务参数检查
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantBusinessParamCheck {
	/**
	 * 业务系统类型
	 * @return
	 */
	String businessType() default "";

	/**
	 * 业务字段属性，多个逗号分隔
	 * @return
	 */
	String businessProp() default "";
}
