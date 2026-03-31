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
package org.trade.payment.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.entity.ExchangeRateLogEntity;
import org.trade.payment.excel.ExchangeRateLogExcel;
import org.trade.payment.service.IExchangeRateLogService;
import org.trade.payment.vo.ExchangeRateLogVO;
import org.trade.payment.wrapper.ExchangeRateLogWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 汇率日志表 控制器
 *
 * @author BladeX
 * @since 2024-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/exchangeRateLog")
@Tag(name = "汇率日志表", name = "汇率历史日志")
public class ExchangeRateLogApiController extends BladeController {

	private final IExchangeRateLogService exchangeRateLogService;


	/**
	 * 汇率日志表 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "汇率修改历史记录分页", description = "传入exchangeRateLog")
	public R<IPage<ExchangeRateLogVO>> list(@Parameter(description = "汇率ID", required = true) @RequestParam Long id, Query query) {
		Map<String, Object> exchangeRateLog = new HashMap<>();
		exchangeRateLog.put("exchangeRateId", id);
		IPage<ExchangeRateLogEntity> pages = exchangeRateLogService.page(Condition.getPage(query),
			Condition.getQueryWrapper(exchangeRateLog, ExchangeRateLogEntity.class).orderByDesc("update_time"));
		return R.data(ExchangeRateLogWrapper.build().pageVO(pages));
	}


}
