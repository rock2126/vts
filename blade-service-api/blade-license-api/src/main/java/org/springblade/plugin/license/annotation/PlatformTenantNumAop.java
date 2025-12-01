package org.springblade.plugin.license.annotation;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.cache.LicenseCache;
import org.springblade.system.entity.Tenant;
import org.springblade.system.feign.ISysClient;
import org.springframework.context.annotation.Configuration;

/**
 * 租户数量检查
 */
@Aspect
@Configuration
@AllArgsConstructor
@Slf4j
public class PlatformTenantNumAop {

	private final ISysClient sysClient;

	@Pointcut("@annotation(org.springblade.plugin.license.annotation.PlatformTenantNumCheck)")
	public void tenantNumCheckServicePointCut() {}

	@Around(value = "tenantNumCheckServicePointCut() && @annotation(platformTenantNumCheck)")
	public Object logAroundService(ProceedingJoinPoint jointPoint, PlatformTenantNumCheck platformTenantNumCheck) throws Throwable {
		// 方法参数
		Tenant tenant = (Tenant)jointPoint.getArgs()[0];
		if (Func.isNotEmpty(tenant) && Func.isNotEmpty(tenant.getId())) {
			log.debug("License授权，租户数量检查，当前为更新操作，不进行校验");
			return jointPoint.proceed();
		}

		// 获取当前租户数量（需要在相关API中增加getTenantNum方法，查询租户总数量）
		R<Long> result = sysClient.getTenantNum();
		if (!result.isSuccess() || Func.isEmpty(result.getData())) {
			throw ServiceException("租户数量查询失败，请重试！");
		}

		// 获取授权数量
		long tenantTotalNum = LicenseCache.getTenantTotalNum();

		// 当前数量是否已达上限
		long currentTenantNum = result.getData();
		log.info("License授权，租户数量检查，授权总数[{}]，当前数量[{}]", tenantTotalNum, currentTenantNum);
		if (currentTenantNum >= tenantTotalNum) {
			throw ServiceException("租户数量已达最大值！");
		}

		return jointPoint.proceed();
	}

	@SneakyThrows
	private Throwable ServiceException(String errorMsg) {
		String errorPackage = "org.springblade.core.log.exception.ServiceException";
		//根据类名获取Class对象
		Class c = Class.forName(errorPackage);
		//参数类型数组
		Class[] parameterTypes = {String.class};
		//根据参数类型获取相应的构造函数
		java.lang.reflect.Constructor constructor = c.getConstructor(parameterTypes);
		//参数数组
		Object[] parameters = {errorMsg};
		//根据获取的构造函数和参数，创建实例
		return (Throwable) constructor.newInstance(parameters);
	}
}
