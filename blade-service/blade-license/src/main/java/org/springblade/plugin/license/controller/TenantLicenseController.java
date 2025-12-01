package org.springblade.plugin.license.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.plugin.license.constant.AppConstant;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.license.entity.TenantLicense;
import org.springblade.plugin.license.service.ITenantLicenseService;
import org.springblade.plugin.license.util.LicenseManage;
import org.springblade.plugin.license.vo.TenantLicenseVO;
import org.springblade.system.cache.DictCache;
import org.springblade.system.entity.Dict;
import org.springblade.system.vo.DictVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * License管理-租户授权 控制器
 *
 * @author zhaoxz
 * @since 2022-07-03
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/tenant-license")
@Api(value = "License管理-租户授权管理", tags = "License管理-租户授权管理接口")
public class TenantLicenseController extends BladeController {

	private final ITenantLicenseService licenseService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入license")
	public R<TenantLicense> detail(TenantLicense license) {
		TenantLicense detail = licenseService.getOne(Condition.getQueryWrapper(license));
		return R.data(detail);
	}

	/**
	 * 分页 License管理-平台授权管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入license")
	public R<IPage<TenantLicense>> list(@ApiIgnore @RequestParam Map<String, Object> license, Query query) {
		IPage<TenantLicense> pages = licenseService.page(Condition.getPage(query), Condition.getQueryWrapper(license, TenantLicense.class));
		return R.data(pages);
	}

	/**
	 * 自定义分页 License管理-平台授权管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入license")
	public R<IPage<TenantLicenseVO>> page(TenantLicenseVO license, Query query) {
		IPage<TenantLicenseVO> pages = licenseService.selectLicensePage(Condition.getPage(query), license);
		return R.data(pages);
	}

	/**
	 * 新增或修改 License管理-平台授权管理
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入license")
	public R submit(@Valid @RequestBody TenantLicense license) {
		if (Func.isAnyBlank(license.getLicenseType(), license.getLimitTenantId())) {
			return R.fail("参数不合法！");
		}
		// 校验有效期
		if (DateUtil.now().getTime() > license.getValidateDate().getTime()) {
			return R.fail("有效期小于当前时间！");
		}
		return R.status(licenseService.saveOrUpdate(license));
	}


	/**
	 * 删除 License管理-平台授权管理
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(licenseService.deleteLogic(Func.toLongList(ids)));
	}

	/**
	 * 获取业务类型
	 *
	 * @return
	 */
	@PostMapping("/lic-types")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "业务类型", notes = "")
	public R getLicenseTypeList() {
		BaseLicenseVO baseLicenseVO = LicenseManage.getBaseLicenseVO();
		// 根据授权类型，返回字段属性信息，避免前端获取全量，过度泄露控制信息
		List<Dict> dictList = DictCache.getList(AppConstant.LIC_DICT_KEY);
		if (Func.isEmpty(dictList)) {
			return R.fail("类型获取失败！");
		}
		List<String> licTypes = Func.toStrList(baseLicenseVO.getLicenseType());
		List<DictVO> list = dictList.stream()
				.filter(dictItem -> !"1".equals(dictItem.getDictKey()) && licTypes.contains(dictItem.getDictKey()))
				.map(dict -> {
					DictVO dictVO = Objects.requireNonNull(BeanUtil.copy(dict, DictVO.class));
					// 获取当前节点的子节点
					List<DictVO> childrenList = dictList.stream()
							.filter(dictItem -> dictItem.getParentId().longValue() == dict.getId().longValue())
							.map(dictItem -> BeanUtil.copy(dictItem, DictVO.class))
							.collect(Collectors.toList());
					dictVO.setChildren(childrenList);
					return dictVO;
				})
				.collect(Collectors.toList());
		return R.data(list);
	}

}
