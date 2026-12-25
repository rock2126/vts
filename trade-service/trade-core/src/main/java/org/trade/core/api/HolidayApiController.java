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
package org.trade.core.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.HolidayEntity;
import org.trade.core.enums.UsableStatus;
import org.trade.core.service.IHolidayService;
import org.trade.core.vo.HolidayVO;
import org.trade.core.vo.SymbolHolidayStatusVO;
import org.trade.core.wrapper.HolidayWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 假期日历 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/holiday")
@Tag(name = "假期日历接口")
public class HolidayApiController extends BladeController {

	private final IHolidayService holidayService;

	/**
	 * 假期日历 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:holiday:detail')")
	@Operation(summary = "假期日历-详情", description = "传入holiday")
	public R<HolidayVO> detail(@Parameter(description = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		HolidayEntity detail = holidayService.getById(id);
		Assert.notNull(detail, I18nUtil.language("validate.not_null", "holiday"));
		return R.data(HolidayWrapper.build().entityVO(detail));
	}
	/**
	 * 假期日历 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:holiday:list')")
	@Operation(summary = "假期日历-分页", description = "传入holiday")
	public R<IPage<HolidayVO>> list(@ApiIgnore @RequestParam Map<String, Object> holiday, Query query) {
		if (holiday.containsKey("status"))
			holiday.put("status", UsableStatus.valueOf((String) holiday.get("status")).getCode());
		IPage<HolidayEntity> pages = holidayService.page(Condition.getPage(query), Condition.getQueryWrapper(holiday, HolidayEntity.class));
		return R.data(HolidayWrapper.build().pageVO(pages));
	}

	/**
	 * 假期日历 新增或修改
	 */
	@ApiLog(value = "假期日历-新增或修改")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:holiday:submit')")
	@Operation(summary = "假期日历-新增或修改", description = "传入holiday")
	public R submit(@Valid @RequestBody HolidayEntity holiday) {
		boolean saveOrUpdate = holidayService.saveOrUpdate(holiday);
		if (saveOrUpdate) holidayService.clearOrUpdateRedisSymbolHoliday();
		return R.status(saveOrUpdate);
	}

	/**
	 * 假期日历 删除
	 */
	@ApiLog(value = "假期日历-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('core:holiday:remove')")
	@Operation(summary = "假期日历-删除", description = "传入ids")
	public R remove(
		@Parameter(description = "主键集合", required = true)
		@NotBlank(message = "{param.not_null}") @RequestParam String ids) {
		boolean removeByIds = holidayService.removeByIds(Func.toLongList(ids));
		if (removeByIds) holidayService.clearOrUpdateRedisSymbolHoliday();
		return R.status(removeByIds);
	}

	/**
	 * 假期日历 判断品种当前是否在假期及未来 35 天合并假期窗口
	 */
	@GetMapping("/symbolIsHoliday")
	@ApiOperationSupport(order = 50)
	@Operation(summary = "假期日历-判断品种当前是否在假期", description = "传入symbols")
	public R<Map<String, SymbolHolidayStatusVO>> symbolIsHoliday(
		@Parameter(description = "品种集合", required = true)
		@NotBlank(message = "{param.not_null}") @RequestParam String symbols) {
		Map<String, SymbolHolidayStatusVO> symbolHoliday = new HashMap<>();
		List<String> symbolList = Func.toStrList(symbols);
		for (String symbol : symbolList) {
			symbolHoliday.put(symbol, holidayService.symbolHolidayStatus(symbol));
		}
		return R.data(symbolHoliday);
	}

}
