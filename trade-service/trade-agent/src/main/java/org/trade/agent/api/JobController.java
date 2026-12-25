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
package org.trade.agent.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.agent.dto.RebateConfigUpdateDTO;
import org.trade.agent.job.RebateJobService;

/**
 * 代理商用户 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMINISTRATOR)
@RequestMapping("agentApi/test")
@Tag(name = "job测试返佣")
public class JobController extends BladeController {

	private final RebateJobService rebateJobService;


	@GetMapping("/test1")
	@Operation(summary = "根据订单生成未结算数据")
	public R test1() {
		rebateJobService.processOrderJob();
		return R.status(true);
	}

	@GetMapping("/test2")
	@Operation(summary = "生成已结算数据")
	public R test2(String param) {
		rebateJobService.processRebateJob(param);
		return R.status(true);
	}

	@GetMapping("/test3")
	@Operation(summary = "实时(REAL_TIME)返佣即时结算")
	public R test3() {
		rebateJobService.instantSettlementJob();
		return R.status(true);
	}

}
