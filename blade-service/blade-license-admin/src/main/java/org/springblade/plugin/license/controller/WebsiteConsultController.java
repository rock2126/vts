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
package org.springblade.plugin.license.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.license.entity.WebsiteConsultEntity;
import org.springblade.plugin.license.vo.WebsiteConsultVO;
import org.springblade.plugin.license.excel.WebsiteConsultExcel;
import org.springblade.plugin.license.wrapper.WebsiteConsultWrapper;
import org.springblade.plugin.license.service.IWebsiteConsultService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 官网留言咨询 控制器
 *
 * @author BladeX
 * @since 2025-05-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("license/websiteConsult")
@Api(value = "官网留言咨询", tags = "官网留言咨询接口")
public class WebsiteConsultController extends BladeController {

	private final IWebsiteConsultService websiteConsultService;

	/**
	 * 官网留言咨询 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入websiteConsult")
	public R<WebsiteConsultVO> detail(WebsiteConsultEntity websiteConsult) {
		WebsiteConsultEntity detail = websiteConsultService.getOne(Condition.getQueryWrapper(websiteConsult));
		return R.data(WebsiteConsultWrapper.build().entityVO(detail));
	}
	/**
	 * 官网留言咨询 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入websiteConsult")
	public R<IPage<WebsiteConsultVO>> list(@ApiIgnore @RequestParam Map<String, Object> websiteConsult, Query query) {
		QueryWrapper<WebsiteConsultEntity> queryWrapper = Condition.getQueryWrapper(websiteConsult, WebsiteConsultEntity.class);
		queryWrapper.orderByDesc("create_time");
		IPage<WebsiteConsultEntity> pages = websiteConsultService.page(Condition.getPage(query), queryWrapper);
		return R.data(WebsiteConsultWrapper.build().pageVO(pages));
	}

	/**
	 * 官网留言咨询 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入websiteConsult")
	public R<IPage<WebsiteConsultVO>> page(WebsiteConsultVO websiteConsult, Query query) {
		IPage<WebsiteConsultVO> pages = websiteConsultService.selectWebsiteConsultPage(Condition.getPage(query), websiteConsult);
		return R.data(pages);
	}

	/**
	 * 官网留言咨询 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入websiteConsult")
	public R save(@Valid @RequestBody WebsiteConsultEntity websiteConsult) {
		return R.status(websiteConsultService.save(websiteConsult));
	}

	/**
	 * 官网留言咨询 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入websiteConsult")
	public R update(@Valid @RequestBody WebsiteConsultEntity websiteConsult) {
		return R.status(websiteConsultService.updateById(websiteConsult));
	}

	/**
	 * 官网留言咨询 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入websiteConsult")
	public R submit(@Valid @RequestBody WebsiteConsultEntity websiteConsult) {
		return R.status(websiteConsultService.saveOrUpdate(websiteConsult));
	}

	/**
	 * 官网留言咨询 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(websiteConsultService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-websiteConsult")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入websiteConsult")
	public void exportWebsiteConsult(@ApiIgnore @RequestParam Map<String, Object> websiteConsult, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<WebsiteConsultEntity> queryWrapper = Condition.getQueryWrapper(websiteConsult, WebsiteConsultEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(WebsiteConsult::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(WebsiteConsultEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<WebsiteConsultExcel> list = websiteConsultService.exportWebsiteConsult(queryWrapper);
		ExcelUtil.export(response, "官网留言咨询数据" + DateUtil.time(), "官网留言咨询数据表", list, WebsiteConsultExcel.class);
	}

}
