package org.springblade.plugin.license.annotation;

import java.lang.annotation.*;

/**
 * 平台交易额检查
 * <p>
 * 集成方式：
 * 1. trade-core 的 pom.xml 中引入 blade-license-api 模块；
 * 2. trade-core 模块 OrdersApiController.createOrder 方法上增加该注解即可；
 * 注意：需要在trade-core模块每天凌晨统计缓存当月交易额
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PlatformTradeAmountCheck {
}
