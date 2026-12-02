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
package org.trade.market.api;

import com.alibaba.fastjson.JSONArray;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.FileUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.market.job.BatchSavePriceCron;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 报价数据 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("marketApi/price")
@Tag(name = "报价数据接口")
public class PriceApiController extends BladeController {

	/**
	 * 查询时间段交易品种价格数据
	 */
	@GetMapping("/symbol")
	@ApiOperationSupport(order = 10)
	@Operation(summary = "查询时间段交易品种价格数据", description = "返回数据格式：timestamp(时间), bid(买盘[卖价]), ask(卖盘[买价]), quoteSourceCode(行情源代码), symbol(行情源品种), sourceTimestamp(行情源时间)")
	public R<JSONArray> symbolPrice(@Parameter(description = "交易品种", required = true) @RequestParam String symbol,
									@Parameter(description = "开始时间") @RequestParam(required = false) Long queryTime) throws IOException {
		long fileTime = queryTime - (queryTime % (60*60*1000));
		String filePath = "/price/" + symbol + "/price-" + symbol + "-" + fileTime + ".json";
		// 文件不存在直接返回null
		if (!Files.exists(Paths.get(filePath))) return R.data(null);

		String priceStr = FileUtil.readToString(new File(filePath), StandardCharsets.UTF_8);
		// 使用StringBuilder来替换第一个和最后一个字符
		StringBuilder priceSb = new StringBuilder();
		priceSb.append("[").append(priceStr).append("]");
		return R.data(JSONArray.parseArray(priceSb.toString()));
	}

}
