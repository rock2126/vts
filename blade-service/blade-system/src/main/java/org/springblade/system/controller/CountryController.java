/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.excel.CountryExcel;
import org.springblade.system.excel.CountryImporter;
import org.springblade.system.service.ICountryService;
import org.springblade.system.vo.CountryVO;
import org.springblade.system.wrapper.CountryWrapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 国家 控制器
 *
 * @author BladeX
 * @since 2024-07-05
 */
@RestController
@AllArgsConstructor
@RequestMapping("system/country")
@Api(value = "国家", tags = "国家接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class CountryController extends BladeController {

	private final ICountryService countryService;

	/**
	 * 国家 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入country")
	public R<CountryVO> detail(CountryEntity country) {
		CountryEntity detail = countryService.getOne(Condition.getQueryWrapper(country));
		return R.data(CountryWrapper.build().entityVO(detail));
	}
	/**
	 * 国家 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入country")
	public R<IPage<CountryVO>> list(@ApiIgnore @RequestParam Map<String, Object> country, Query query) {
		QueryWrapper<CountryEntity> queryWrapper = Condition.getQueryWrapper(country, CountryEntity.class);
		queryWrapper.orderByAsc("sort");
		IPage<CountryEntity> pages = countryService.page(Condition.getPage(query), queryWrapper);
		return R.data(CountryWrapper.build().pageVO(pages));
	}

	/**
	 * 国家 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入country")
	public R<IPage<CountryVO>> page(CountryVO country, Query query) {
		IPage<CountryVO> pages = countryService.selectCountryPage(Condition.getPage(query), country);
		return R.data(pages);
	}

	/**
	 * 国家 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入country")
	public R save(@Valid @RequestBody CountryEntity country) {
		return R.status(countryService.save(country));
	}

	/**
	 * 国家 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入country")
	public R update(@Valid @RequestBody CountryEntity country) {
		return R.status(countryService.updateById(country));
	}

	/**
	 * 国家 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入country")
	public R submit(@Valid @RequestBody CountryEntity country) {
		return R.status(countryService.saveOrUpdate(country));
	}

	/**
	 * 国家 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(countryService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-country")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入country")
	public void exportCountry(@ApiIgnore @RequestParam Map<String, Object> country, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<CountryEntity> queryWrapper = Condition.getQueryWrapper(country, CountryEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(Country::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(CountryEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<CountryExcel> list = countryService.exportCountry(queryWrapper);
		ExcelUtil.export(response, "国家数据" + DateUtil.time(), "国家数据表", list, CountryExcel.class);
	}

	/**
	 * 导入数据
	 */
	@PostMapping("import-country")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "导入数据", notes = "传入excel")
	public R importUser(MultipartFile file, Integer isCovered) {
		CountryImporter countryImporter = new CountryImporter(countryService, isCovered == 1);
		ExcelUtil.save(file, countryImporter, CountryExcel.class);
		return R.success("操作成功");
	}

	/**
	 * 导出模板
	 */
	@GetMapping("export-template")
	@ApiOperationSupport(order = 14)
	@ApiOperation(value = "导出模板")
	public void exportUser(HttpServletResponse response) {
		List<CountryExcel> list = new ArrayList<>();
		ExcelUtil.export(response, "国家数据模板", "国家数据表", list, CountryExcel.class);
	}

}
