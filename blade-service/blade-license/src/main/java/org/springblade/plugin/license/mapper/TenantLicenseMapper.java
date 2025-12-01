package org.springblade.plugin.license.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.vo.TenantLicenseVO;

import java.util.List;

/**
 * License管理-租户授权 Mapper 接口
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface TenantLicenseMapper extends BaseMapper<TenantLicense> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	List<TenantLicenseVO> selectLicensePage(IPage page, TenantLicenseVO license);

}
