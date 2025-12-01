package org.springblade.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.system.dto.AppVersionManagementDTO;
import org.springblade.system.dto.AppVersionManagementQryDTO;
import org.springblade.system.dto.AppVersionManagementSearchDTO;
import org.springblade.system.entity.AppVersionManagement;
import org.springblade.system.vo.AppVersionManagementVO;

import java.util.List;

public interface IAppVersionManagementService extends IService<AppVersionManagement> {

	List<AppVersionManagement> getAllVersions();
	AppVersionManagementVO getVersionById(Long id);
	Boolean addVersion(AppVersionManagementDTO version);
	Boolean updateVersion(AppVersionManagementDTO version);
	Boolean deleteVersion(Long id);
	Boolean addRemark(Long id, String remark);

	AppVersionManagement getAppVersion(AppVersionManagementQryDTO appVersionManagementQryDTO);

	Boolean setAbControl(Long id, Boolean abControl);

    IPage<AppVersionManagementVO> selectPage(IPage<AppVersionManagementVO> page, AppVersionManagementSearchDTO appVersionManagementSearchDTO);
}
