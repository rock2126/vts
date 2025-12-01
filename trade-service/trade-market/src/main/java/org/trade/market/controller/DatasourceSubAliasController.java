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
import org.trade.market.entity.DatasourceSubAliasEntity;
import org.trade.market.vo.DatasourceSubAliasVO;
import org.trade.market.excel.DatasourceSubAliasExcel;
import org.trade.market.wrapper.DatasourceSubAliasWrapper;
import org.trade.market.service.IDatasourceSubAliasService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 行情源订阅别名 控制器
 *
 * @author BladeX
 * @since 2025-04-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("market/datasourceSubAlias")
@Api(value = "行情源订阅别名", tags = "行情源订阅别名接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class DatasourceSubAliasController extends BladeController {

	private final IDatasourceSubAliasService datasourceSubAliasService;

	/**
	 * 行情源订阅别名 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入datasourceSubAlias")
	public R<DatasourceSubAliasVO> detail(DatasourceSubAliasEntity datasourceSubAlias) {
		DatasourceSubAliasEntity detail = datasourceSubAliasService.getOne(Condition.getQueryWrapper(datasourceSubAlias));
		return R.data(DatasourceSubAliasWrapper.build().entityVO(detail));
	}
	/**
	 * 行情源订阅别名 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入datasourceSubAlias")
	public R<IPage<DatasourceSubAliasVO>> list(@ApiIgnore @RequestParam Map<String, Object> datasourceSubAlias, Query query) {
		IPage<DatasourceSubAliasEntity> pages = datasourceSubAliasService.page(Condition.getPage(query), Condition.getQueryWrapper(datasourceSubAlias, DatasourceSubAliasEntity.class));
		return R.data(DatasourceSubAliasWrapper.build().pageVO(pages));
	}

	/**
	 * 行情源订阅别名 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入datasourceSubAlias")
	public R<IPage<DatasourceSubAliasVO>> page(DatasourceSubAliasVO datasourceSubAlias, Query query) {
		IPage<DatasourceSubAliasVO> pages = datasourceSubAliasService.selectDatasourceSubAliasPage(Condition.getPage(query), datasourceSubAlias);
		return R.data(pages);
	}

	/**
	 * 行情源订阅别名 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入datasourceSubAlias")
	public R save(@Valid @RequestBody DatasourceSubAliasEntity datasourceSubAlias) {
		return R.status(datasourceSubAliasService.save(datasourceSubAlias));
	}

	/**
	 * 行情源订阅别名 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入datasourceSubAlias")
	public R update(@Valid @RequestBody DatasourceSubAliasEntity datasourceSubAlias) {
		return R.status(datasourceSubAliasService.updateById(datasourceSubAlias));
	}

	/**
	 * 行情源订阅别名 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入datasourceSubAlias")
	public R submit(@Valid @RequestBody DatasourceSubAliasEntity datasourceSubAlias) {
		return R.status(datasourceSubAliasService.saveOrUpdate(datasourceSubAlias));
	}

	/**
	 * 行情源订阅别名 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(datasourceSubAliasService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-datasourceSubAlias")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入datasourceSubAlias")
	public void exportDatasourceSubAlias(@ApiIgnore @RequestParam Map<String, Object> datasourceSubAlias, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<DatasourceSubAliasEntity> queryWrapper = Condition.getQueryWrapper(datasourceSubAlias, DatasourceSubAliasEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(DatasourceSubAlias::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(DatasourceSubAliasEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<DatasourceSubAliasExcel> list = datasourceSubAliasService.exportDatasourceSubAlias(queryWrapper);
		ExcelUtil.export(response, "行情源订阅别名数据" + DateUtil.time(), "行情源订阅别名数据表", list, DatasourceSubAliasExcel.class);
	}

}
