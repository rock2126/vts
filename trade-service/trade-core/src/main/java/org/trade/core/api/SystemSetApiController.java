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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.system.feign.ISysClient;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.*;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.vo.save.SystemSetVO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * 系统参数设置 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/systemSet")
@Tag(name = "系统参数设置", name = "系统参数设置接口")
public class SystemSetApiController extends BladeController {

	private final ISymbolConfService symbolConfService;
	private final ISysClient sysClient;
	private final MessageSource messageSource;

	/**
	 * 系统参数-详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:systemSet:detail')")
	@Operation(summary = "系统参数-详情", description = "传入manager")
	public R<SystemSetVO> detail() {
		SystemSetVO systemSetVO = new SystemSetVO();
		R<String> timeZoneR = sysClient.getParamValue("trade.time-zone");
		systemSetVO.setTimeZone(timeZoneR.isSuccess() ? timeZoneR.getData() : null);
		R<String> daylightTimeR = sysClient.getParamValue("trade.daylight-time");
		systemSetVO.setDaylightTime(daylightTimeR.isSuccess() ? daylightTimeR.getData() : null);
		R<String> dailyR = sysClient.getParamValue("trade.daily");
		systemSetVO.setDaily(dailyR.isSuccess() ? dailyR.getData() : null);

		return R.data(systemSetVO);
	}

	/**
	 * 系统参数-修改
	 */
	@ApiLog(value = "系统参数-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:systemSet:update')")
	@Operation(summary = "系统参数-修改", description = "传入manager")
	public R update(@Valid @RequestBody SystemSetVO systemSetVO) {
		R<Boolean> timeZoneR = sysClient.setParamValue("trade.time-zone", systemSetVO.getTimeZone());
		R<Boolean> dailyR = sysClient.setParamValue("trade.daily", systemSetVO.getDaily());
		Boolean daylightTimeBl = symbolConfService.convertDaylightTime(Boolean.valueOf(systemSetVO.getDaylightTime()));
		return R.status(timeZoneR.isSuccess() && daylightTimeBl && dailyR.isSuccess());
	}

	/**
	 * 多语言国际化查询
	 * @param key
	 * @return
	 */
	@GetMapping("/language")
	@ApiOperationSupport(order = 30)
	@Operation(summary = "多语言国际化查询", description = "传入manager")
	public String getLanguage(@Parameter(description = "多语言key", required = true) @NotNull(message = "{param.not_null}") @RequestParam String key) {
		return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
	}

}
