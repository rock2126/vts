package org.springblade.plugin.license.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.license.entity.TenantLicense;

/**
 * License管理-租户授权表数据传输对象实体类
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TenantLicenseDTO extends TenantLicense {
	private static final long serialVersionUID = 1L;

}
