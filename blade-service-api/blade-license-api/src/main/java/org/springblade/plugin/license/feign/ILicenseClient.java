package org.springblade.plugin.license.feign;


import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.plugin.license.vo.LicenseTypeProp;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign接口类
 *
 * @author zhaoxz
 */
@FeignClient(
		value = AppConstant.APPLICATION_LICENSE_NAME,
		fallback = ILicenseClientFallback.class
)
public interface ILicenseClient {

	String API_PREFIX = "/client";
	String PLATFORM_IS_NOT_EMPTY_LICENSE = API_PREFIX + "/license/is-not-empty";
	String PLATFORM_AUTHORIZATION_TYPE = API_PREFIX + "/license/platform-authorization-type";
	String PLATFORM_AUTHORIZATION_IS_VALID = API_PREFIX + "/license/platform-authorization-authorization";
	String PLATFORM_AUTHORIZATION_BY_TYPE = API_PREFIX + "/license/platform-authorization-by-type";
	String PLATFORM_SETTING_VALUE_BY_TYPE = API_PREFIX + "/license/platform-setting-by-type";

	String TENANT_AUTHORIZATION_IS_VALID = API_PREFIX + "/license/tenant-authorization-is-valid";
	String TENANT_SETTING_VALUE_BY_TYPE = API_PREFIX + "/license/tenant-setting-value-by-type";

	String LICENSE_CHECK_MACHINE_SN = API_PREFIX + "/license/check-machine-sn";
	String LICENSE_REMOTE_CHECK_LICENSE = API_PREFIX + "/license/remote-check-license";

	/**
	 * 校验机器码
	 * @return
	 */
	@GetMapping(LICENSE_CHECK_MACHINE_SN)
	R<Boolean> checkMachineSn(@RequestParam String machineSn);

	/**
	 * 请求远程鉴权
	 * @return
	 */
//	@GetMapping(LICENSE_REMOTE_CHECK_LICENSE)
//	R<Boolean> remoteCheckLicense() throws Exception;

	/**
	 * 授权是否非空
	 *
	 * @return
	 */
	@GetMapping(PLATFORM_IS_NOT_EMPTY_LICENSE)
	R<Boolean> isNotEmptyLicense();

	/**
	 * 平台授权类型， 多个逗号分隔
	 * data返回格式：1,2
	 *
	 * @return
	 */
	@GetMapping(PLATFORM_AUTHORIZATION_TYPE)
	R platformAuthorizationType();

	/**
	 * 授权是否有效
	 * data返回格式：true/false
	 *
	 * @return
	 */
	@GetMapping(PLATFORM_AUTHORIZATION_IS_VALID)
	R<Boolean> platformAuthorizationIsValid();

	/**
	 * 查询授权信息，根据授权类型，返回每个类型对应的属性key/value
	 *
	 * @param licTypes 授权类型
	 * @return
	 */
	@GetMapping(PLATFORM_AUTHORIZATION_BY_TYPE)
	R<List<LicenseTypeProp>> platformAuthorizationByType(@RequestParam String licTypes);

	/**
	 * 查询类型指定的KEY的value值
	 *
	 * @param licType 授权类型
	 * @param key     属性KEY
	 * @return
	 */
	@GetMapping(PLATFORM_SETTING_VALUE_BY_TYPE)
	R platformSettingValueByType(@RequestParam String licType, @RequestParam String key);

	/**
	 * 租户授权是否在有效期
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @return
	 */
	@GetMapping(TENANT_AUTHORIZATION_IS_VALID)
	R<Boolean> tenantAuthorizationIsValid(@RequestParam String tenantId, @RequestParam String licType);

	/**
	 * 查询租户参数授权
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @param key      属性
	 * @return
	 */
	@GetMapping(TENANT_SETTING_VALUE_BY_TYPE)
	R tenantSettingValueByType(@RequestParam String tenantId, @RequestParam String licType, @RequestParam String key);
}
