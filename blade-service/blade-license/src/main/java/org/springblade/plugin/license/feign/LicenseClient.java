package org.springblade.plugin.license.feign;


import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.service.ITenantLicenseService;
import org.springblade.plugin.license.util.LicenseDictUtil;
import org.springblade.plugin.license.util.LicenseManage;
import org.springblade.plugin.license.vo.LicenseTypeProp;
import org.springblade.system.cache.DictCache;
import org.springblade.system.vo.DictVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * Feign接口类
 *
 * @author zhaoxz
 */
@NonDS
@ApiIgnore
@RestController
@AllArgsConstructor
public class LicenseClient implements ILicenseClient {

	private final ITenantLicenseService tenantLicenseService;

	/**
	 * 校验机器码
	 *
	 * @return
	 */
	@Override
	public R<Boolean> checkMachineSn(String machineSn) {
		return R.data(LicenseManage.checkMachineSn(machineSn));
	}

	/**
	 * 请求远程鉴权
	 * @return
	 */
//	@Override
//	public R<Boolean> remoteCheckLicense() throws Exception {
//		return R.data(LicenseManage.remoteCheckLicense(null,null,null,null,null));
//	}

	/**
	 * 授权是否非空
	 *
	 * @return
	 */
	@Override
	public R<Boolean> isNotEmptyLicense() {
		return R.status(Func.isNotEmpty(LicenseManage.getCurrentLicense()));
	}

	/**
	 * 平台授权类型， 多个逗号分隔
	 * data返回格式：1,2
	 *
	 * @return
	 */
	@Override
	@GetMapping(PLATFORM_AUTHORIZATION_TYPE)
	public R platformAuthorizationType() {
		return R.data(LicenseManage.getBaseLicenseVO().getLicenseType());
	}

	/**
	 * 平台是否在有效期内
	 * data返回格式：true/false
	 *
	 * @return
	 */
	@Override
	@GetMapping(PLATFORM_AUTHORIZATION_IS_VALID)
	public R<Boolean> platformAuthorizationIsValid() {
		return R.data(LicenseManage.checkValidateDate());
	}

	/**
	 * 平台授权信息
	 *
	 * @param licTypes 支持多个，逗号分隔
	 * @return
	 */
	@Override
	@GetMapping(PLATFORM_AUTHORIZATION_BY_TYPE)
	public R<List<LicenseTypeProp>> platformAuthorizationByType(String licTypes) {
		if (Func.isEmpty(licTypes)) {
			return R.fail("参数不能为空！");
		}
		return R.data(LicenseDictUtil.authorizationInfoByLicType(licTypes));
	}

	/**
	 * 查询类型指定的KEY的value值
	 *
	 * @param licType 单个类型，不支持多个
	 * @param key     属性KEY
	 * @return
	 */
	@Override
	@GetMapping(PLATFORM_SETTING_VALUE_BY_TYPE)
	public R platformSettingValueByType(String licType, String key) {
		// 验证资源类型
		List<String> licTypeList = Func.toStrList(LicenseManage.getBaseLicenseVO().getLicenseType());
		if (!licTypeList.contains(licType)) {
			return R.fail("Lic类型不合法！");
		}
		// 类型与属性是否匹配（防止窜类型获取KEY）
		// 根据授权类型，返回字段属性信息，避免前端获取全量，过度泄露控制信息
		DictVO dictVO = LicenseDictUtil.GetLicenseDictByType(DictCache.getList(AppConstant.LIC_DICT_KEY), licType);

		if (Func.isEmpty(dictVO.getChildren())
				|| dictVO.getChildren().stream().anyMatch(item -> JSONObject.parseObject(item.getDictKey()).containsKey(key))
		) {
			return R.fail("Lic类型与KEY不匹配！");
		}

		JSONObject licJsonObj = JSONObject.parseObject(LicenseManage.getCurrentLicense());
		return R.data(licJsonObj.get(key));
	}

	/**
	 * 租户授权是否在有效期
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @return
	 */
	@Override
	@GetMapping(TENANT_AUTHORIZATION_IS_VALID)
	public R<Boolean> tenantAuthorizationIsValid(String tenantId, String licType) {
		TenantLicense tenantLicense = tenantLicenseService.getTenantLicense(tenantId, licType);
		return R.data(tenantLicense.getValidateDate().getTime() > DateUtil.now().getTime());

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
	@GetMapping(TENANT_SETTING_VALUE_BY_TYPE)
	public R tenantSettingValueByType(String tenantId, String licType, String key) {
		TenantLicense tenantLicense = tenantLicenseService.getTenantLicense(tenantId, licType);
		if (Func.isEmpty(tenantLicense.getLicenseParams())) {
			return R.data(null);
		}
		JSONObject props = JSONObject.parseObject(Func.toJson(tenantLicense.getLicenseParams()));
		return R.data(props.get(key));
	}

}
