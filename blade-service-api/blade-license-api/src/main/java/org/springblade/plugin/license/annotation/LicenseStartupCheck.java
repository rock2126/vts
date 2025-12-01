package org.springblade.plugin.license.annotation;

import org.springblade.plugin.license.constant.LicenseCheck;

import java.lang.annotation.*;

/**
 * 启动时校验License
 * <p>
 * 集成方式：
 * 1. 在项目的 pom.xml 中引入 blade-license-api 模块；
 * 2. 在项目的启动类加上注解；@LicenseStartupCheck({LicenseCheck.CHECK_MACHINE_SN, LicenseCheck.CHECK_VALIDATE_DATE})
 */
@Inherited
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface LicenseStartupCheck {

	LicenseCheck[] value() default {}; // 支持传入多个条件参数
}
