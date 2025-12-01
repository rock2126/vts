package org.springblade.plugin.license.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.vo.CurrentAuthInfoVO;

import java.util.List;

/**
 * License管理-系统当前授权 Mapper 接口
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
public interface CurrentAuthInfoMapper extends BaseMapper<CurrentAuthInfo> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param license
	 * @return
	 */
	List<CurrentAuthInfoVO> selectLicensePage(IPage page, CurrentAuthInfoVO license);

}
