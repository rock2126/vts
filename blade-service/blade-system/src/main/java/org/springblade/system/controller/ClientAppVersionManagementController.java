package org.springblade.system.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.system.dto.AppVersionManagementQryDTO;
import org.springblade.system.entity.AppVersionManagement;
import org.springblade.system.service.IAppVersionManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping("/client/version")
@Api(value = "APP版本管理客户端", tags = "APP版本管理客户端")
public class ClientAppVersionManagementController {
	@Autowired
	private IAppVersionManagementService versionService;

	@GetMapping("/getAppVersion")
	@ApiOperation(value = "查找最新的版本信息", notes = "")
	public R<AppVersionManagement> getAppVersion(AppVersionManagementQryDTO appVersionManagementQryDTO) {
		return R.data(versionService.getAppVersion(appVersionManagementQryDTO));
	}
}
