package org.springblade.plugin.license.cache;

import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.license.constant.AppConstant;

public class CacheUtil {
	/**
	 * 租户模式， 默认关闭状态
	 * 1. lic授权为整个系统授权，所以关闭
	 * 2. 后续为每个租户分配数量时，为租户级别，需要显示传入打开。
	 */
	private static final Boolean TENANT_MODE = Boolean.FALSE;

	/**
	 * 格式化缓存KEY
	 *
	 * @param keyPrefix 前缀
	 * @param key       key
	 * @return
	 */
	public static String formatCacheKey(String keyPrefix, String key) {
		return formatCacheName(AppConstant.LICENSE_CACHE, TENANT_MODE).concat(keyPrefix).concat(String.valueOf(key));
	}

	public static String formatCacheKey(Boolean tenantMode, String keyPrefix, String key) {
		return formatCacheName(AppConstant.LICENSE_CACHE, tenantMode).concat(keyPrefix).concat(String.valueOf(key));
	}

	/**
	 * 格式化缓存KEY
	 *
	 * @param cacheName  系统名称
	 * @param tenantMode 租户模式，true时，会根据登录租户进行拼接
	 * @param keyPrefix  前缀
	 * @param key        key
	 * @return
	 */
	public static String formatCacheKey(String cacheName, Boolean tenantMode, String keyPrefix, String key) {
		return formatCacheName(cacheName, tenantMode).concat(keyPrefix).concat(String.valueOf(key));
	}

	/**
	 * 格式化缓存名称
	 *
	 * @param cacheName  系统名称
	 * @param tenantMode 租户模式，true时，会根据登录租户进行拼接
	 * @return
	 */
	public static String formatCacheName(String cacheName, Boolean tenantMode) {
		return !tenantMode ? cacheName : formatCacheName(cacheName, AuthUtil.getTenantId());
	}

	/**
	 * 格式化缓存名称
	 *
	 * @param cacheName 系统名称
	 * @param tenantId  租户ID
	 * @return
	 */
	public static String formatCacheName(String cacheName, String tenantId) {
		return StringUtil.isBlank(tenantId) ? cacheName : tenantId.concat(":").concat(cacheName);
	}
}
