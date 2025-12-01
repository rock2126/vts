package org.springblade.plugin.license.annotation;

import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.license.cache.LicenseCache;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Map;

/**
 * 系统有效期拦截
 */
@Aspect
@Configuration
@AllArgsConstructor
@Slf4j
public class PlatformValidateAop {
	public final static String TENANT_HEADER_KEY = "Tenant-Id";

	@Pointcut("@annotation(org.springblade.plugin.license.annotation.PlatformValidateCheck)")
	public void systemValidateCheckServicePointCut() {
	}

	@Around(value = "systemValidateCheckServicePointCut() && @annotation(platformValidateCheck)")
	public Object logAroundService(ProceedingJoinPoint jointPoint, PlatformValidateCheck platformValidateCheck) throws Throwable {
		log.info("License校验 ，param：{}", Arrays.toString(jointPoint.getArgs()));
		// 获取租户ID
		String tenantId = Func.isEmpty(AuthUtil.getTenantId()) ? WebUtil.getRequest().getHeader(TENANT_HEADER_KEY) : AuthUtil.getTenantId();
		// 校验系统是否在有效期内，有效期内，则直接跳出，不再有效期时则验证用户角色身份
		boolean emptyLicense = !LicenseCache.isNotEmptyLicense();
		if (!emptyLicense && LicenseCache.platformAuthorizationIsValid()) {
			return jointPoint.proceed();
		}

		// 由于正常登录也要查询用户信息，所以此处先执行方法体，借用方法体中的返回信息，避免产生多次查询用户信息操作
		Object result = jointPoint.proceed();

		// 方法返回为BladeUserDetails类型，由于未进行pom引用，此处直接转换为map取值，并获取返回的角色别名字段
		Map<String, Object> resultMap = BeanUtil.toMap(result);
		String roleAliasList = Func.toStr(resultMap.get("roleName"), "");

		// 判断是否为管理租户（000000）的 administrator 角色操作
		if (BladeConstant.ADMIN_TENANT_ID.equals(tenantId) && hasAppointedRoleAlias(roleAliasList, RoleConstant.ADMINISTRATOR)) {
			// 管理租户的 administrator 可以登录系统，执行方法，处理返回结果，增加平台授权不合法标识
			Kv detailKV = (Kv) resultMap.get("detail");
			detailKV.set("platformValid", false);
			return result;
		} else {

			// 空授权情况下，情况下，不允许使用
			if (emptyLicense) {
				throw getExceptionInstance("平台授权已到期，请联系管理员！");
			}

			// 判断是否限制管理员操作
			boolean isLimitAdmin = LicenseCache.isLimitAdminOperation();
			log.debug("License校验，系统授权已过期，是否限制管理员操作：{}", isLimitAdmin);

			// 租户的普通管理员及用户（含管理租户）
			if (hasAppointedRoleAlias(roleAliasList, RoleConstant.ADMIN) && !isLimitAdmin) {
				// 授权过期，不限制管理员时，且当前登录用户是管理员才可以继续操作；
				return jointPoint.proceed();
			} else {
				// 普通用户，授权过期情况下，不允许使用
				throw getExceptionInstance("平台授权已到期，请联系管理员！");
			}
		}
	}

	/**
	 * 当前登录用户是否具有指定的角色别名
	 *
	 * @param roleAliasList
	 * @param roleAlias
	 * @return
	 */
	public boolean hasAppointedRoleAlias(String roleAliasList, String roleAlias) {
		// 用户未赋予角色信息，直接放行登录
		if (Func.isEmpty(roleAliasList)) {
			return false;
		}
		return Arrays.stream(Func.split(roleAliasList, ",")).anyMatch(item -> item.equals(roleAlias));
	}

	/**
	 * 获取 oauth2 异常实例
	 *
	 * @param errorMsg 错误描述
	 * @return
	 */
	@SneakyThrows
	private Throwable getExceptionInstance(String errorMsg) {
		String errorPackage = "org.springframework.security.oauth2.common.exceptions.UserDeniedAuthorizationException";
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
