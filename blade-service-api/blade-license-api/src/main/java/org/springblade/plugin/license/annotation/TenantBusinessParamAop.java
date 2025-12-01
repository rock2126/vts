package org.springblade.plugin.license.annotation;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.license.cache.LicenseCache;
import org.springframework.context.annotation.Configuration;

import javax.servlet.http.HttpServletRequest;

/**
 * 业务参数检查
 * 集成方式：
 * 1. pom.xml 引入 blade-license-api 模块;
 * 2. 方法上增加注解，并指定业务类型、参数名称（多个逗号分隔）
 * 3。实现业务数据处理拦截
 */
@Aspect
@Configuration
@AllArgsConstructor
@Slf4j
public class TenantBusinessParamAop {
	public final static String TENANT_HEADER_KEY = "Tenant-Id";

	@Pointcut("@annotation(org.springblade.plugin.license.annotation.TenantBusinessParamCheck)")
	public void businessParamCheckServicePointCut() {}

	@Around(value = "businessParamCheckServicePointCut() && @annotation(tenantBusinessParamCheck)")
	public Object logAroundService(ProceedingJoinPoint jointPoint, TenantBusinessParamCheck tenantBusinessParamCheck) throws Throwable {
		HttpServletRequest request = WebUtil.getRequest();
		// 获取租户ID
		String tenantId = Func.isEmpty(AuthUtil.getTenantId()) ? request.getHeader(TENANT_HEADER_KEY) : AuthUtil.getTenantId();
		log.info("License授权，业务参数检查，租户ID[{}]，当前系统类型：{}，参数名称：{}", tenantId, tenantBusinessParamCheck.businessType(), tenantBusinessParamCheck.businessProp());
		// 获取当前租户的属性设置
//		String settingVal = LicenseCache.tenantSettingValueByType(tenantId, tenantBusinessParamCheck.businessType(), tenantBusinessParamCheck.businessProp());
		// 获取方法参数值
//		jointPoint.getArgs()
		return jointPoint.proceed();
	}
}
