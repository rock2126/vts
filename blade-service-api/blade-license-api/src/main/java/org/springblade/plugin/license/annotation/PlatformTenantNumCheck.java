package org.springblade.plugin.license.annotation;

import java.lang.annotation.*;

/**
 * 租户数量检查
 * <p>
 * 集成方式：
 * 1. blade-system 的 pom.xml 中引入 blade-license-api 模块；
 * 2. blade-system 模块 TenantServiceImpl.submitTenant 方法上增加该注解即可；
 * <p>
 * 注意事项：
 * 由于要获取租户总数量，原框架缺少查询总数方法，需要在扩展 blade-system 模块的feign方法，增加相关内容如下：
 * a. blade-system-api 中 ISysClient 增加接口；
 *
 * String TENANT_NUM = API_PREFIX + "/tenant-num";
 *
 * @GetMapping(TENANT_NUM)
 * R<Long> getTenantNum();
 * <p>
 * b. blade-system-api 中 ISysClientFallback 中增加异常实现；
 * @Overde
 * public R<Long> getTenantNum() {
 *  return R.fail("获取数据失    );
 * }
 * <p>
 * c. blade-system 中 SysClient 增加接口实现
 * @Override
 * @GetMapping(TENANT_NUM)
 * public R<Long> getTenantNum() {
 *  return R.data(tenantService.count(Wrappers.<Tenant>lambdaQuery().eq(Tenant::getIsDeleted, BladeConstant.DB_NOT_DELETED)));
 * }
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface PlatformTenantNumCheck {
}
