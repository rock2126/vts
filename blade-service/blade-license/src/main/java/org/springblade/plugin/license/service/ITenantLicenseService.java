package org.springblade.plugin.license.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.vo.TenantLicenseVO;

/**
 * License管理-租户授权 服务类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface ITenantLicenseService extends BaseService<TenantLicense> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	IPage<TenantLicenseVO> selectLicensePage(IPage<TenantLicenseVO> page, TenantLicenseVO license);

	/**
	 * 查询租户授权
	 *
	 * @param tenantId 租户ID
	 * @param licType  业务类型
	 * @return
	 */
	TenantLicense getTenantLicense(String tenantId, String licType);

}
