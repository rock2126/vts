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

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.enums.OrderType;
import org.trade.core.enums.SymbolCalculationType;
import org.trade.core.service.*;
import org.trade.core.vo.SymbolConfVO;
import org.trade.core.vo.SymbolsVO;
import org.trade.core.vo.page.SymbolsPageVO;
import org.trade.core.vo.save.SymbolAndConfAddVO;
import org.trade.core.vo.save.SymbolAndConfUpdateVO;
import org.trade.core.vo.search.SymbolsSearchVO;
import org.trade.core.wrapper.SymbolConfWrapper;
import org.trade.core.wrapper.SymbolsWrapper;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 交易品种 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/symbols")
@Api(value = "交易品种", tags = "交易品种接口")
public class SymbolsApiController extends BladeController {

	private final ISymbolsService symbolsService;
	private final ISymbolGroupService symbolGroupService;
	private final ISymbolConfService symbolConfService;
	private final IAccountGroupSymbolsService accountGroupSymbolsService;

	/**
	 * 交易品种 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:symbols:detail')")
	@ApiOperation(value = "交易品种-详情", notes = "传入id")
	public R<SymbolsPageVO> detail(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		// 根据ID查询品种信息
		SymbolsEntity symbols = symbolsService.getById(id);
		Assert.notNull(symbols, I18nUtil.language("validate.not_null", "symbols"));

		// 根据品种信息中配置关联ID查询品种配置信息
		SymbolConfEntity symbolConf = symbolConfService.getById(symbols.getSymbolConfId());
		SymbolConfVO symbolConfVO = SymbolConfWrapper.build().entityVO(symbolConf);
		symbolConfVO.setOrderType(orderTypeCodeByEnum(symbolConfVO.getOrderType()));

		// 合并查询结果
		SymbolsPageVO symbolsApi = new SymbolsPageVO();
		BeanUtils.copyProperties(symbols, symbolsApi);
		symbolsApi.setSymbolConf(symbolConfVO);
		return R.data(symbolsApi);
	}

	/**
	 * 交易品种 详情
	 */
	@GetMapping("/symbol/detail")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "交易品种-详情", notes = "传入symbol")
	public R<SymbolsVO> detail(@ApiParam(value = "symbol", required = true) @NotNull(message = "{param.not_null}") @RequestParam String symbol) {
		// 根据ID查询品种信息
		SymbolsEntity symbolsEntity = symbolsService.getSymbol(symbol);
		Assert.notNull(symbolsEntity, I18nUtil.language("validate.not_null", "symbols"));

		return R.data(SymbolsWrapper.build().entityVO(symbolsEntity));
	}

	/**
	 * 交易品种 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:symbols:page')")
	@ApiOperation(value = "交易品种-自定义分页", notes = "传入symbols")
	public R<IPage<SymbolsPageVO>> page(SymbolsSearchVO symbolsSearchVO, Query query) {
		IPage<SymbolsPageVO> pages = symbolsService.selectSymbolsPage(Condition.getPage(query), symbolsSearchVO);
		return R.data(pages);
	}

	/**
	 * 交易品种 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 21)
	@PreAuth("hasPermission('core:symbols:list')")
	@ApiOperation(value = "交易品种-分页", notes = "传入symbols")
	public R<List<SymbolsVO>> list() {
		QueryWrapper<SymbolsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.select("id", "symbol");
		queryWrapper.eq("status", "1");
		queryWrapper.eq("is_deleted", 0);
		List<SymbolsEntity> list = symbolsService.list(queryWrapper);
		return R.data(SymbolsWrapper.build().listVO(list));
	}

	/**
	 * 交易品种 树形结构
	 */
	@GetMapping("/tree")
	@ApiOperationSupport(order = 22)
//	@PreAuth("hasPermission('core:symbols:tree')")
	@ApiOperation(value = "交易品种-树形结构", notes = "树形结构")
	public R<JSONArray> tree() {
		JSONArray symbolTree = symbolsService.symbolTree();
		return R.data(symbolTree);
	}

	/**
	 * 交易品种 新增
	 */
	@ApiLog(value = "交易品种-新增")
	@PostMapping("/add")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:symbols:add')")
	@ApiOperation(value = "交易品种-新增", notes = "传入symbols")
	public R add(@Valid @RequestBody SymbolAndConfAddVO symbolAndConfAdd) {
		// 交易品种名不能包含 - _ , ;
		Assert.isTrue(!symbolAndConfAdd.getSymbol().matches(".*[-_,;].*"), I18nUtil.language("core.code_not_special_characters"));
		// 外汇品种配置验证
		foreignValidate(symbolAndConfAdd.getCalculationType(), symbolAndConfAdd.getSymbol(), symbolAndConfAdd.getBaseCurrency(), symbolAndConfAdd.getProfitCurrency());

		symbolAndConfAdd.setOrderType(orderTypeEnumByCode(symbolAndConfAdd.getOrderType()));
		Boolean save = symbolsService.addSymbolAndConf(symbolAndConfAdd);

		// 更新交易品种点差
		if (save) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(save);
	}

	/**
	 * 交易品种 修改
	 */
	@ApiLog(value = "交易品种-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('core:symbols:update')")
	@ApiOperation(value = "交易品种-修改", notes = "传入symbols")
	@CacheEvict(cacheNames = RedisKey.SYMBOL_INFO, key = "#symbolAndConfUpdate.symbol")
	public R update(@Valid @RequestBody SymbolAndConfUpdateVO symbolAndConfUpdate) {
		// 交易品种名不能包含 - _ , ;
		Assert.isTrue(!symbolAndConfUpdate.getSymbol().matches(".*[-_,;].*"), I18nUtil.language("core.code_not_special_characters"));
		// 外汇品种配置验证
		foreignValidate(symbolAndConfUpdate.getCalculationType(), symbolAndConfUpdate.getSymbol(), symbolAndConfUpdate.getBaseCurrency(), symbolAndConfUpdate.getProfitCurrency());

		symbolAndConfUpdate.setOrderType(orderTypeEnumByCode(symbolAndConfUpdate.getOrderType()));
		Boolean update = symbolsService.updateSymbolAndConf(symbolAndConfUpdate);

		// 更新交易品种点差
		if (update) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(update);
	}

	/**
	 * 交易品种 删除
	 */
	@ApiLog(value = "交易品种-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('core:symbols:remove')")
	@ApiOperation(value = "交易品种-删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		Boolean remove = symbolsService.removeSymbolAndConf(id);
		// 更新交易品种点差
		if (remove) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(remove);
	}

	/**
	 * 订单类型 code转枚举
	 * @param codeStr
	 * @return
	 */
	private String orderTypeCodeByEnum(String codeStr) {
		String[] type = codeStr.split(",");
		String[] typeEnum = new String[type.length];
		for (int i = 0; i < type.length; i ++) {
			typeEnum[i] = OrderType.getByCode(type[i]).name();
		}
		String typeEnumStr = String.join(",", typeEnum);
		return typeEnumStr;
	}

	/**
	 * 订单类型 枚举转code
	 * @param enumStr
	 * @return
	 */
	private String orderTypeEnumByCode(String enumStr) {
		String[] typeEnum = enumStr.split(",");
		String[] typeCode = new String[typeEnum.length];
		for (int i = 0; i < typeEnum.length; i ++) {
			typeCode[i] = OrderType.valueOf(typeEnum[i]).getCode();
		}
		String typeCodeStr = String.join(",", typeCode);
		return typeCodeStr;
	}

	/**
	 * 外汇品种配置验证
	 * @param calculationType
	 * @param symbol
	 * @param baseCurrency
	 * @param profitCurrency
	 */
	private void foreignValidate(SymbolCalculationType calculationType, String symbol, String baseCurrency, String profitCurrency) {
		if (calculationType == SymbolCalculationType.FOREIGN_CURRENCY) {
			Assert.isTrue(symbol.length() == 6, I18nUtil.language("core.forex_symbol_set_error"));
			String baseCurrencyStr = symbol.substring(0, 3);
			String profitCurrencyStr = symbol.substring(3, 6);
			Assert.isTrue(baseCurrency.equals(baseCurrencyStr), I18nUtil.language("core.forex_base_currency_set_error"));
			Assert.isTrue(profitCurrency.equals(profitCurrencyStr), I18nUtil.language("core.forex_profit_currency_set_error"));
		}
	}
}
