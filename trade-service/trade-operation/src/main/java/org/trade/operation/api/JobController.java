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
package org.trade.operation.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.operation.job.OperationJobHandler;
import org.trade.operation.job.OperationReportJobHandler;


@RestController
@AllArgsConstructor
@RequestMapping("operationApi/job")
@Api(value = "job测试", tags = "job测试")
public class JobController extends BladeController {


	private final OperationJobHandler operationJobHandler;

	@PostMapping("/countActiveUserJob")
	@ApiOperation(value = "活跃用户统计", notes = "")
	public R countActiveUserJob(String param) throws Exception {
		operationJobHandler.getOperationByDay(param);
		return R.status(true);
	}

}
