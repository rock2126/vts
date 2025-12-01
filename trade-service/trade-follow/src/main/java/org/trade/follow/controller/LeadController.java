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
package org.trade.follow.controller;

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
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.vo.LeadVO;
import org.trade.follow.excel.LeadExcel;
import org.trade.follow.wrapper.LeadWrapper;
import org.trade.follow.service.ILeadService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * 带单人 控制器
 *
 * @author BladeX
 * @since 2024-07-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("follow/lead")
@Api(value = "带单人", tags = "带单人接口")
public class LeadController extends BladeController {

	private final ILeadService leadService;

	/**
	 * 带单人 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入lead")
	public R<LeadVO> detail(LeadEntity lead) {
		LeadEntity detail = leadService.getOne(Condition.getQueryWrapper(lead));
		return R.data(LeadWrapper.build().entityVO(detail));
	}
	/**
	 * 带单人 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入lead")
	public R<IPage<LeadVO>> list(@ApiIgnore @RequestParam Map<String, Object> lead, Query query) {
		IPage<LeadEntity> pages = leadService.page(Condition.getPage(query), Condition.getQueryWrapper(lead, LeadEntity.class));
		return R.data(LeadWrapper.build().pageVO(pages));
	}

	/**
	 * 带单人 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入lead")
	public R<IPage<LeadVO>> page(LeadVO lead, Query query) {
		IPage<LeadVO> pages = leadService.selectLeadPage(Condition.getPage(query), lead);
		return R.data(pages);
	}

	/**
	 * 带单人 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入lead")
	public R save(@Valid @RequestBody LeadEntity lead) {
		return R.status(leadService.save(lead));
	}

	/**
	 * 带单人 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入lead")
	public R update(@Valid @RequestBody LeadEntity lead) {
		return R.status(leadService.updateById(lead));
	}

	/**
	 * 带单人 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入lead")
	public R submit(@Valid @RequestBody LeadEntity lead) {
		return R.status(leadService.saveOrUpdate(lead));
	}

	/**
	 * 带单人 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(leadService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出数据
	 */
	@GetMapping("/export-lead")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出数据", notes = "传入lead")
	public void exportLead(@ApiIgnore @RequestParam Map<String, Object> lead, BladeUser bladeUser, HttpServletResponse response) {
		QueryWrapper<LeadEntity> queryWrapper = Condition.getQueryWrapper(lead, LeadEntity.class);
		//if (!AuthUtil.isAdministrator()) {
		//	queryWrapper.lambda().eq(Lead::getTenantId, bladeUser.getTenantId());
		//}
//		queryWrapper.lambda().eq(LeadEntity::getIsDeleted, BladeConstant.DB_NOT_DELETED);
		List<LeadExcel> list = leadService.exportLead(queryWrapper);
		ExcelUtil.export(response, "带单人数据" + DateUtil.time(), "带单人数据表", list, LeadExcel.class);
	}

}
