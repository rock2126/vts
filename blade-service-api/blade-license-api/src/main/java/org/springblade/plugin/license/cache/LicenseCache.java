package org.springblade.plugin.license.cache;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.redis.cache.CacheKey;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.plugin.license.feign.ILicenseClient;
import org.springframework.lang.Nullable;

import java.time.Duration;
import java.util.function.Supplier;


/**
 * License缓存工具类
 * 注意:
 * 1. 不要使用LicenseManage内存工具类，启动在lic服务自身，外部模块引用无法获取内存信息;
 * 2. 防止篡改缓存内容，让越过lic本身验证，所有lic相关缓存5分钟过期一次，始终保持授权和文件一致性（文件在启动服务时加载到内存）；
 * 3. 框架层 CacheUtil 无法设置过期时间，此处不使用，直接用 bladeRedis 对象 (存储在redis的内容进行加密)；
 *
 * @author zhaoxz
 */
@Slf4j
public class LicenseCache extends CacheUtil {

	private static String aesKey = "pc401QiroY1O4nzIKFpVRNBvygXwYoKn";	// AES 加密key
	private static BladeRedis bladeRedis;

	private static BladeRedis getBladeRedis() {
		if (bladeRedis == null) {
			bladeRedis = SpringUtil.getBean(BladeRedis.class);
		}
		return bladeRedis;
	}

	private static ILicenseClient licenseClient;

	private static ILicenseClient getLicenseClient() {
		if (licenseClient == null) {
			licenseClient = SpringUtil.getBean(ILicenseClient.class);
		}
		return licenseClient;
	}

	/**
	 * 封装GET方法
	 * 查询不到缓存时，查询数据库，并反向设置缓存
	 *
	 * @param cacheKey
	 * @param loader
	 * @param <T>
	 * @return
	 */
	@Nullable
	public static <T> T get(CacheKey cacheKey, Supplier<T> loader) {
		String key = cacheKey.getKey();
		T value = getBladeRedis().get(key);
		if (value != null) {
			String valueAseDecrypt = AesUtil.decryptFormBase64ToString(value.toString(), aesKey);// 解密返回
			return (T) valueAseDecrypt;
		} else {
			value = loader.get();
			if (value == null) {
				return null;
			} else {
				Duration expire = cacheKey.getExpire();
				String valueAseEncrypt = AesUtil.encryptToBase64(value.toString(), aesKey);// 加密存储
				if (expire == null) {
					getBladeRedis().set(key, valueAseEncrypt);
				} else {
					getBladeRedis().setEx(key, valueAseEncrypt, expire);
				}
				return value;
			}
		}
	}

	//-------------------------------------------------- 系统级授权处理 start-----------------------------------------------------------


	/**
	 * 当前License是否非空
	 *
	 * @return
	 */
	public static boolean isNotEmptyLicense(){
		return get(new CacheKey(formatCacheKey("license:params:", "notempty"), Duration.ofMinutes(5)), () -> {
			R<Boolean> result = getLicenseClient().isNotEmptyLicense();
			return result.isSuccess() && result.getData();
		});
	}


	/**
	 * 是否在有效期内
	 *
	 * @return
	 */
	public static boolean platformAuthorizationIsValid() {
		return get(new CacheKey(formatCacheKey("license:params:", "valid"), Duration.ofMinutes(5)), () -> {
			R<Boolean> result = getLicenseClient().platformAuthorizationIsValid();
			return result.getData();
		});
	}

	/**
	 * 是否限制管理员操作
	 *
	 * @return true：限制操作，false:不限制操作
	 */
	public static boolean isLimitAdminOperation() {
		return get(new CacheKey(formatCacheKey("license:params:", String.format("%s_value", AppConstant.BUSINESS_BASE_INFO_LIMIT_ADMIN_PROP)), Duration.ofMinutes(5)), () -> {
			R result = getLicenseClient().platformSettingValueByType(AppConstant.BUSINESS_BASE_INFO_KEY, AppConstant.BUSINESS_BASE_INFO_LIMIT_ADMIN_PROP);
			return !"1".equals(Func.toStr(result.getData()));
		});
	}

	/**
	 * 租户总数量
	 *
	 * @return
	 */
	public static Long getTenantTotalNum() {
		return Func.toLong(get(new CacheKey(formatCacheKey("license:params:", String.format("%s_value", AppConstant.BUSINESS_BASE_INFO_TENANT_NUM_PROP)), Duration.ofMinutes(5)), () -> {
			R result = getLicenseClient().platformSettingValueByType(AppConstant.BUSINESS_BASE_INFO_KEY, AppConstant.BUSINESS_BASE_INFO_TENANT_NUM_PROP);
			return result.getData();
		}), 1);
	}

	/**
	 * 查询 指定类型下 的KEY的value值
	 *
	 * @param licType
	 * @param key
	 * @return
	 */
	public static String platformSettingValueByType(String licType, String key) {
		return get(new CacheKey(formatCacheKey("license:params:", String.format("%s_value", key)), Duration.ofMinutes(5)), () -> {
			R result = getLicenseClient().platformSettingValueByType(licType, key);
			return Func.toStr(result.getData());
		});
	}

	//-------------------------------------------------- 系统级授权处理 end-----------------------------------------------------------

	//-------------------------------------------------- 租户级分配控制 start-----------------------------------------------------------

	/**
	 * 租户业务授权是否有效
	 *
	 * @param tenantId 租户ID
	 * @param licType  授权类型
	 * @return
	 */
	public static Boolean tenantAuthorizationIsValid(String tenantId, String licType) {
		return get(new CacheKey(formatCacheKey(true, "license:params:", "valid"), Duration.ofMinutes(5)), () -> {
			R<Boolean> result = getLicenseClient().tenantAuthorizationIsValid(tenantId, licType);
			return result.getData();
		});
	}

	/**
	 * 查询租户参数授权
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @param key      属性
	 * @return
	 */
	public static String tenantSettingValueByType(String tenantId, String licType, String key) {
		return get(new CacheKey(formatCacheKey(true, "license:params:", String.format("%s_value", key)), Duration.ofMinutes(5)), () -> {
			R result = getLicenseClient().tenantSettingValueByType(tenantId, licType, key);
			return Func.toStr(result.getData());
		});
	}
}
