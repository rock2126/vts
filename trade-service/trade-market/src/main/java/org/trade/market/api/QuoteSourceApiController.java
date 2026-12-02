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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.SpringUtil;
import org.springblade.system.feign.ISysClient;
import org.springframework.web.bind.annotation.*;
import org.springblade.common.constant.RedisKey;
import org.trade.market.conf.StaticCacheInfo;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.entity.QuoteSourceSubAliasEntity;
import org.trade.market.enums.ConnectStatus;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IQuoteSourceService;
import org.trade.market.service.IQuoteSourceSubAliasService;
import org.trade.market.service.IQuoteSourceMarketService;
import org.trade.market.vo.QuoteSourceSubAliasVO;
import org.trade.market.vo.QuoteSourceSubmitVO;
import org.trade.market.vo.QuoteSourceVO;
import org.trade.market.wrapper.QuoteSourceSubAliasWrapper;
import org.trade.market.wrapper.QuoteSourceWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

/**
 * 行情源 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("marketApi/quoteSource")
@Tag(name = "行情源接口")
public class QuoteSourceApiController extends BladeController {

	private final ISysClient sysClient;
	private final IQuoteSourceService quoteSourceService;
	private final IQuoteSourceSubAliasService quoteSourceSubAliasService;

	/**
	 * 行情源 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@PreAuth("hasPermission('market:quote-source:detail')")
	@Operation(summary = "行情源-详情", description = "传入null")
	public R<QuoteSourceVO> detail(@Parameter(description = "主键id", required = true) @NotNull @RequestParam Long id) {
		QuoteSourceEntity quoteSourceEntity = quoteSourceService.getById(id);
		QuoteSourceVO quoteSource = QuoteSourceWrapper.build().entityVO(quoteSourceEntity);

		// 添加订阅品种
		List<String> subSymbols = new ArrayList<>();
		Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
		while (subKeys.hasMoreElements()) {
			String subKey = subKeys.nextElement();
			String[] split = subKey.split("-");
			if (split.length == 2 && split[0].equals(quoteSource.getCode())) {
				subSymbols.add(split[1]);
			}
		}
		quoteSource.setSubSymbols(subSymbols);
		// 行情源连接状态
		IQuoteSourceMarketService quoteSourceMarketService = quoteSourceService.getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
		Boolean connect = quoteSourceMarketService.isConnect(quoteSource.getCode());
		quoteSource.setConnectStatus(connect ? ConnectStatus.CONNECTING : ConnectStatus.DISCONNECT);

		return R.data(quoteSource);
	}

	/**
	 * 行情源 列表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('market:quote-source:list')")
	@Operation(summary = "行情源-列表", description = "传入null")
	public R<List<QuoteSourceVO>> list(String code) {
		QueryWrapper<QuoteSourceEntity> queryWrapper = new QueryWrapper<>();
		if (code != null) queryWrapper.like("code", code);
		queryWrapper.orderByAsc("sort");
		List<QuoteSourceEntity> lists = quoteSourceService.list(queryWrapper);
		List<QuoteSourceVO> quoteSourceList = QuoteSourceWrapper.build().listVO(lists);

		for (QuoteSourceVO quoteSource : quoteSourceList) {
			// 行情源连接状态
			IQuoteSourceMarketService quoteSourceMarketService = quoteSourceService.getQuoteSourceMarketService(quoteSource.getQuoteSourceType());
			Boolean connect = quoteSourceMarketService.isConnect(quoteSource.getCode());
			quoteSource.setConnectStatus(connect ? ConnectStatus.CONNECTING : ConnectStatus.DISCONNECT);
		}
		return R.data(quoteSourceList);
	}

	/**
	 * 行情源配置 新增或修改
	 */
	@ApiLog(value = "行情源-新增或修改")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('market:quote-source:submit')")
	@Operation(summary = "行情源配置-新增或修改", description = "传入quoteSource")
	public R submit(@Valid @RequestBody QuoteSourceSubmitVO quoteSourceSubmit) {
		return R.status(quoteSourceService.updateQuoteSourceConfig(quoteSourceSubmit));
	}

	/**
	 * 行情源配置 删除
	 */
	@ApiLog(value = "行情源-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 25)
	@PreAuth("hasPermission('market:quote-source:remove')")
	@Operation(summary = "行情源配置-删除", description = "传入quoteSource")
	public R remove(@Parameter(description = "主键ID", required = true) @RequestParam Long id) {
		return R.status(quoteSourceService.removeDs(id));
	}

	/**
	 * 行情源 启用/禁用
	 */
	@ApiLog(value = "行情源-启用/禁用")
	@PostMapping("/status")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('market:quote-source:status')")
	@Operation(summary = "行情源-启用/禁用", description = "传入id,status")
	public R status(@Parameter(description = "主键id", required = true) @NotNull @RequestParam Long id,
					@Parameter(description = "状态", required = true) @NotNull @RequestParam UsableStatus status) {
		return R.status(quoteSourceService.updateStatus(id, status));
	}

	/**
	 * 行情源 排序
	 */
	@ApiLog(value = "行情源-排序")
	@PostMapping("/sort")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('market:quote-source:sort')")
	@Operation(summary = "行情源-排序", description = "传入id,status")
	public R sort(@Parameter(description = "主键id", required = true) @NotNull @RequestParam String ids) {
		return R.status(quoteSourceService.updateSort(ids));
	}

	/**
	 * 行情源 查询超时时间
	 */
	@PostMapping("/getTimeout")
	@ApiOperationSupport(order = 100)
	@PreAuth("hasPermission('market:quote-source:getTimeout')")
	@Operation(summary = "行情源-查询超时时间", description = "传入null")
	public R<Long> getTimeout() {
		return R.data(quoteSourceService.getTimeout());
	}

	/**
	 * 行情源 设置超时时间
	 */
	@ApiLog(value = "行情源-设置超时时间")
	@PostMapping("/setTimeout")
	@ApiOperationSupport(order = 110)
	@PreAuth("hasPermission('market:quote-source:setTimeout')")
	@Operation(summary = "行情源-设置超时时间", description = "传入timeout")
	public R setTimeout(@Parameter(description = "超时时间", required = true) @NotNull @RequestParam Long timeout) {
		R<Boolean> setTimeoutR = sysClient.setParamValue("market.quote-source.timeout", String.valueOf(timeout));
		return R.status(setTimeoutR.isSuccess());
	}

	/**
	 * 行情源订阅别名 订阅别名列表
	 */
	@GetMapping("/subAlias/list")
	@ApiOperationSupport(order = 200)
	@PreAuth("hasPermission('market:quote-source:subAlias:list')")
	@Operation(summary = "行情源-订阅别名列表", description = "传入quoteSourceId")
	public R<List<QuoteSourceSubAliasVO>> list(@Parameter(description = "行情源ID", required = true) @RequestParam Long quoteSourceId) {
		List<QuoteSourceSubAliasEntity> quoteSourceList = quoteSourceSubAliasService.list(new QueryWrapper<QuoteSourceSubAliasEntity>().eq("quote_source_id", quoteSourceId));
		return R.data(QuoteSourceSubAliasWrapper.build().listVO(quoteSourceList));
	}

	/**
	 * 行情源订阅别名 新增或修改
	 */
	@ApiLog(value = "行情源-订阅别名新增或修改")
	@PostMapping("/subAlias/submit")
	@ApiOperationSupport(order = 210)
	@PreAuth("hasPermission('market:quote-source:subAlias:submit')")
	@Operation(summary = "行情源-订阅别名新增或修改", description = "传入quoteSourceSubAlias")
	public R submit(@Valid @RequestBody QuoteSourceSubAliasEntity quoteSourceSubAlias) {
		QueryWrapper<QuoteSourceSubAliasEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("quote_source_id", quoteSourceSubAlias.getQuoteSourceId());
		queryWrapper.eq("alias", quoteSourceSubAlias.getAlias());
		if (quoteSourceSubAlias.getId() != null) queryWrapper.ne("id", quoteSourceSubAlias.getId());
		long count = quoteSourceSubAliasService.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.market_sub_alias_repeat"));

		return R.status(quoteSourceSubAliasService.saveOrUpdate(quoteSourceSubAlias));
	}

	/**
	 * 行情源订阅别名 删除
	 */
	@ApiLog(value = "行情源-订阅别名删除")
	@PostMapping("/subAlias/remove")
	@ApiOperationSupport(order = 220)
	@PreAuth("hasPermission('market:quote-source:subAlias:remove')")
	@Operation(summary = "行情源-订阅别名删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		return R.status(quoteSourceSubAliasService.removeByIds(Func.toLongList(ids)));
	}
}
