package org.springblade.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.system.dto.AppVersionManagementDTO;
import org.springblade.system.dto.AppVersionManagementSearchDTO;
import org.springblade.system.entity.*;
import org.springblade.system.service.IAppVersionManagementService;
import org.springblade.system.service.IRegionService;
import org.springblade.system.vo.AppVersionManagementVO;
import org.springblade.system.vo.RegionListVO;
import org.springblade.system.vo.RegionVO;
import org.springblade.system.wrapper.AppVersionManagementWrapper;
import org.springblade.system.wrapper.CountryWrapper;
import org.springblade.system.wrapper.RegionWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@RequestMapping("/api/version")
@Api(value = "APP版本管理", tags = "APP版本管理接口")
//@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class AppVersionManagementController {

	private final IRegionService regionService;

	@Autowired
	private IAppVersionManagementService versionService;

	@GetMapping("/list")
	@ApiOperation(value = "列表分页", notes = "")
	public R<IPage<AppVersionManagementVO>> list(AppVersionManagementSearchDTO appVersionManagementSearchDTO, Query query) {
		IPage<AppVersionManagementVO> pages = versionService.selectPage(Condition.getPage(query), appVersionManagementSearchDTO);
		return R.data(pages);
	}

	@GetMapping("/{id}")
	@ApiOperation(value = "详情", notes = "")
	public R<AppVersionManagementVO> detail(@PathVariable Long id) {
		return R.data(versionService.getVersionById(id));
	}

	@PostMapping("/add")
	@ApiOperation(value = "新增", notes = "")
	public R addVersion(@RequestBody AppVersionManagementDTO version) {
		return R.status(versionService.addVersion(version));
	}

	@PostMapping("/update")
	@ApiOperation(value = "更新", notes = "")
	public R updateVersion(@RequestBody AppVersionManagementDTO version) {
		return R.status(versionService.updateVersion(version));
	}

	@PostMapping("/delete/{id}")
	@ApiOperation(value = "删除", notes = "")
	public R deleteVersion(@PathVariable Long id) {
		return R.status(versionService.deleteVersion(id));
	}

	@PostMapping("/remark/{id}")
	@ApiOperation(value = "添加备注", notes = "")
	public boolean addRemark(@PathVariable Long id, @RequestParam String remark) {
		return versionService.addRemark(id, remark);
	}

	@PostMapping("/setAbControl/{id}")
	@ApiOperation(value = "开关", notes = "")
	public R setAbControl(@PathVariable Long id, @RequestParam Boolean abControl) {
		return R.status(versionService.setAbControl(id, abControl));
	}

	@GetMapping("/getRegionListTree")
	@ApiOperation(value = "区域列表", notes = "")
	public R<List<RegionListVO>> getRegionList() {
		List<RegionListVO> regionList=regionService.getProvincesAndCities();
		return R.data(regionList);
	}

}
