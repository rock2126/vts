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
package org.springblade.core.log.api;


import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.log.model.LogApi;
import org.springblade.core.log.model.LogError;
import org.springblade.core.log.model.LogUsual;
import org.springblade.core.log.service.ILogApiService;
import org.springblade.core.log.service.ILogErrorService;
import org.springblade.core.log.service.ILogUsualService;
import org.springblade.core.log.vo.LogSearchVO;
import org.springblade.core.log.vo.LogUsualSearchVO;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 日志 控制器
 *
 * @author Chill
 */
@NonDS
@RestController
@AllArgsConstructor
@RequestMapping("/logs")
@Api(value = "日志", tags = "日志接口")
public class LogsController {

	private final ILogApiService logApiService;
	private final ILogUsualService logUsualService;
	private final ILogErrorService logErrorService;

	/**
	 * API日志-查询单条
	 */
	@GetMapping("/api/detail")
	@ApiOperation(value = "API日志-查询单条", notes = "传入logId")
	public R<LogApi> apiDetail(@ApiParam(value = "id", required = true) @NotNull(message = "请传入日志ID") @RequestParam Long id) {
		return R.data(logApiService.getById(id));
	}

	/**
	 * API日志-查询多条(分页)
	 */
	@GetMapping("/api/list")
	@ApiOperation(value = "API日志-查询多条(分页)", notes = "传入参数")
	public R<IPage<LogApi>> apiList(LogSearchVO logSearchVO, Query query) {
		IPage<LogApi> pages = logApiService.selectLogApiPage(Condition.getPage(query), logSearchVO);
		return R.data(pages);
	}

	/**
	 * 错误日志-查询单条
	 */
	@GetMapping("/error/detail")
	@ApiOperation(value = "错误日志-查询单条", notes = "传入logId")
	public R<LogError> errorDetail(@ApiParam(value = "id", required = true) @NotNull(message = "请传入日志ID") @RequestParam Long id) {
		return R.data(logErrorService.getById(id));
	}

	/**
	 * 错误日志-查询多条(分页)
	 */
	@GetMapping("/error/list")
	@ApiOperation(value = "错误日志-查询多条(分页)", notes = "传入参数")
	public R<IPage<LogError>> errorList(LogSearchVO logSearchVO, Query query) {
		IPage<LogError> pages = logErrorService.selectLogErrorPage(Condition.getPage(query), logSearchVO);
		return R.data(pages);
	}

	/**
	 * 通用日志-查询单条
	 */
	@GetMapping("/usual/detail")
	@ApiOperation(value = "通用日志-查询单条", notes = "传入logId")
	public R<LogUsual> usualDetail(@ApiParam(value = "id", required = true) @NotNull(message = "请传入日志ID") @RequestParam Long id) {
		return R.data(logUsualService.getById(id));
	}

	/**
	 * 通用日志-查询多条(分页)
	 */
	@GetMapping("/usual/list")
	@ApiOperation(value = "通用日志-查询多条(分页)", notes = "传入参数")
	public R<IPage<LogUsual>> usualList(LogUsualSearchVO logUsualSearchVO, Query query) {
		IPage<LogUsual> pages = logUsualService.selectLogUsualPage(Condition.getPage(query), logUsualSearchVO);
		return R.data(pages);
	}
}
