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
package org.trade.core.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.service.IHolidayService;
import org.trade.core.vo.HolidayVO;
import org.trade.core.wrapper.HolidayWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 假期日历 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("trade/holiday")
@Api(value = "假期日历", tags = "假期日历接口")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
public class HolidayController extends BladeController {

	private final IHolidayService holidayService;

	/**
	 * 假期日历 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入holiday")
	public R<HolidayVO> detail(HolidayEntity holiday) {
		HolidayEntity detail = holidayService.getOne(Condition.getQueryWrapper(holiday));
		return R.data(HolidayWrapper.build().entityVO(detail));
	}
	/**
	 * 假期日历 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入holiday")
	public R<IPage<HolidayVO>> list(@ApiIgnore @RequestParam Map<String, Object> holiday, Query query) {
		IPage<HolidayEntity> pages = holidayService.page(Condition.getPage(query), Condition.getQueryWrapper(holiday, HolidayEntity.class));
		return R.data(HolidayWrapper.build().pageVO(pages));
	}

	/**
	 * 假期日历 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入holiday")
	public R<IPage<HolidayVO>> page(HolidayVO holiday, Query query) {
		IPage<HolidayVO> pages = holidayService.selectHolidayPage(Condition.getPage(query), holiday);
		return R.data(pages);
	}

	/**
	 * 假期日历 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入holiday")
	public R save(@Valid @RequestBody HolidayEntity holiday) {
		return R.status(holidayService.save(holiday));
	}

	/**
	 * 假期日历 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入holiday")
	public R update(@Valid @RequestBody HolidayEntity holiday) {
		return R.status(holidayService.updateById(holiday));
	}

	/**
	 * 假期日历 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入holiday")
	public R submit(@Valid @RequestBody HolidayEntity holiday) {
		return R.status(holidayService.saveOrUpdate(holiday));
	}

	/**
	 * 假期日历 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(holidayService.removeByIds(Func.toLongList(ids)));
	}

}
