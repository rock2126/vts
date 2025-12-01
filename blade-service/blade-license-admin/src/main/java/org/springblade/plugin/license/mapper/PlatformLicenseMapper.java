package org.springblade.plugin.license.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.vo.PlatformLicenseVO;

import java.util.List;

/**
 * License管理-平台授权管理 Mapper 接口
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface PlatformLicenseMapper extends BaseMapper<PlatformLicense> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	List<PlatformLicenseVO> selectLicensePage(IPage page, PlatformLicenseVO license);

}
