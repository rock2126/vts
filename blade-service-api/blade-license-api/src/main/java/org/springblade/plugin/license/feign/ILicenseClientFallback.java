package org.springblade.plugin.license.feign;

import org.springblade.plugin.license.vo.LicenseTypeProp;
import org.springblade.core.tool.api.R;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feign失败配置
 *
 * @author Chill
 */
@Component
public class ILicenseClientFallback implements ILicenseClient {

	/**
	 * 校验机器码
	 * @return
	 */
	@Override
	public R<Boolean> checkMachineSn(String machineSn) {
		return R.fail("校验机器码失败");
	}

	/**
	 * 请求远程鉴权
	 * @return
	 */
//	@Override
//	public R<Boolean> remoteCheckLicense() {
//		return R.fail("请求远程鉴权失败");
//	}

	/**
	 * 是否空授权
	 *
	 * @return
	 */
	@Override
	public R<Boolean> isNotEmptyLicense() {
		return R.fail("获取数据失败");
	}

	/**
	 * 授权类型， 多个逗号分隔
	 * data返回格式：1,2
	 *
	 * @return
	 */
	@Override
	public R platformAuthorizationType() {
		return R.fail("获取数据失败");
	}

	/**
	 * 授权是否有效
	 * data返回格式：true/false
	 *
	 * @return
	 */
	@Override
	public R<Boolean> platformAuthorizationIsValid() {
		return R.data(false);
	}

	/**
	 * 查询授权信息，根据授权类型，返回每个类型对应的属性key/value
	 *
	 * @param licTypes 授权类型
	 * @return
	 */
	@Override
	public R<List<LicenseTypeProp>> platformAuthorizationByType(String licTypes) {
		return R.fail("获取数据失败");
	}

	/**
	 * 查询类型指定的KEY的value值
	 *
	 * @param licType 单个类型，不支持多个
	 * @param key     属性KEY
	 * @return
	 */
	@Override
	public R platformSettingValueByType(String licType, String key) {
		return R.fail("获取数据失败");
	}

	/**
	 * 租户授权是否在有效期
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @return
	 */
	@Override
	public R<Boolean> tenantAuthorizationIsValid(String tenantId, String licType) {
		return R.data(false);
	}

	/**
	 * 查询租户参数授权
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @param key      属性
	 * @return
	 */
	@Override
	public R tenantSettingValueByType(String tenantId, String licType, String key) {
		return R.fail("获取数据失败");
	}
}
