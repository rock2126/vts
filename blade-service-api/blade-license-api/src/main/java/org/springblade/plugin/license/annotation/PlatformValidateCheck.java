package org.springblade.plugin.license.annotation;

import java.lang.annotation.*;


/**
 * 系统有效期检查
 * <p>
 * 集成方式：
 * 1. blade-auth 的 pom.xml 中引入 blade-license-api 模块；
 * 2. blade-auth 模块 BladeUserDetailsServiceImpl.loadUserByUsername 方法上增加该注解即可；
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PlatformValidateCheck {
}
