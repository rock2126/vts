package org.springblade.plugin.license.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.license.entity.TenantLicense;

/**
 * License管理-租户授权表视图实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TenantLicenseVO extends TenantLicense {
	private static final long serialVersionUID = 1L;

}
