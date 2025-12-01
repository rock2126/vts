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
package org.trade.market.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.vo.DatasourceVO;
import org.trade.market.excel.DatasourceExcel;
import org.trade.market.wrapper.DatasourceWrapper;
import org.trade.market.service.IDatasourceService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 行情源配置 控制器
 *
 * @author BladeX
 * @since 2025-03-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("market/datasource")
@Api(value = "行情源配置", tags = "行情源配置接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class DatasourceController extends BladeController {

	private final IDatasourceService datasourceService;

	/**
	 * 行情源配置 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入datasource")
	public R<DatasourceVO> detail(DatasourceEntity datasource) {
		DatasourceEntity detail = datasourceService.getOne(Condition.getQueryWrapper(datasource));
		return R.data(DatasourceWrapper.build().entityVO(detail));
	}
	/**
	 * 行情源配置 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入datasource")
	public R<IPage<DatasourceVO>> list(@ApiIgnore @RequestParam Map<String, Object> datasource, Query query) {
		QueryWrapper<DatasourceEntity> queryWrapper = Condition.getQueryWrapper(datasource, DatasourceEntity.class);
		queryWrapper.orderByAsc("sort");
		IPage<DatasourceEntity> pages = datasourceService.page(Condition.getPage(query), queryWrapper);
		return R.data(DatasourceWrapper.build().pageVO(pages));
	}

	/**
	 * 行情源配置 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入datasource")
	public R<IPage<DatasourceVO>> page(DatasourceVO datasource, Query query) {
		IPage<DatasourceVO> pages = datasourceService.selectDatasourcePage(Condition.getPage(query), datasource);
		return R.data(pages);
	}

	/**
	 * 行情源配置 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入datasource")
	public R save(@Valid @RequestBody DatasourceEntity datasource) {
		return R.status(datasourceService.save(datasource));
	}

	/**
	 * 行情源配置 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入datasource")
	public R update(@Valid @RequestBody DatasourceEntity datasource) {
		return R.status(datasourceService.updateById(datasource));
	}

	/**
	 * 行情源配置 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入datasource")
	public R submit(@Valid @RequestBody DatasourceEntity datasource) {
		return R.status(datasourceService.saveOrUpdate(datasource));
	}

	/**
	 * 行情源配置 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(datasourceService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-datasource")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入datasource")
	public void exportDatasource(@ApiIgnore @RequestParam Map<String, Object> datasource, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<DatasourceEntity> queryWrapper = Condition.getQueryWrapper(datasource, DatasourceEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(Datasource::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(DatasourceEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<DatasourceExcel> list = datasourceService.exportDatasource(queryWrapper);
		ExcelUtil.export(response, "行情源配置数据" + DateUtil.time(), "行情源配置数据表", list, DatasourceExcel.class);
	}

}
