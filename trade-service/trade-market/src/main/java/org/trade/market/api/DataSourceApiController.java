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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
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
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.entity.DatasourceSubAliasEntity;
import org.trade.market.enums.ConnectStatus;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IDatasourceService;
import org.trade.market.service.IDatasourceSubAliasService;
import org.trade.market.service.IDsMarketService;
import org.trade.market.vo.DatasourceSubAliasVO;
import org.trade.market.vo.DatasourceSubmitVO;
import org.trade.market.vo.DatasourceVO;
import org.trade.market.wrapper.DatasourceSubAliasWrapper;
import org.trade.market.wrapper.DatasourceWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

/**
 * 行情数据源 控制器
 *
 * @author trade
 * @since 2024-05-11
 */
@RestController
@AllArgsConstructor
@RequestMapping("marketApi/dataSource")
@Api(value = "行情数据源", tags = "行情数据源接口")
public class DataSourceApiController extends BladeController {

	private final ISysClient sysClient;
	private final IDatasourceService datasourceService;
	private final IDatasourceSubAliasService datasourceSubAliasService;

	/**
	 * 行情数据源 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@PreAuth("hasPermission('market:dataSource:detail')")
	@ApiOperation(value = "行情数据源-详情", notes = "传入null")
	public R<DatasourceVO> detail(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		DatasourceEntity datasourceEntity = datasourceService.getById(id);
		DatasourceVO datasource = DatasourceWrapper.build().entityVO(datasourceEntity);

		// 添加订阅品种
		List<String> subSymbols = new ArrayList<>();
		Enumeration<String> subKeys = StaticCacheInfo.subscribeSymbolMap.keys();
		while (subKeys.hasMoreElements()) {
			String subKey = subKeys.nextElement();
			String[] split = subKey.split("-");
			if (split.length == 2 && split[0].equals(datasource.getCode())) {
				subSymbols.add(split[1]);
			}
		}
		datasource.setSubSymbols(subSymbols);
		// 行情源连接状态
		IDsMarketService dsMarketService = datasourceService.getDsMarketService(datasource.getDsType());
		Boolean connect = dsMarketService.isConnect(datasource.getCode());
		datasource.setConnectStatus(connect ? ConnectStatus.CONNECTING : ConnectStatus.DISCONNECT);

		return R.data(datasource);
	}

	/**
	 * 行情数据源 列表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('market:dataSource:list')")
	@ApiOperation(value = "行情数据源-列表", notes = "传入null")
	public R<List<DatasourceVO>> list(String code) {
		QueryWrapper<DatasourceEntity> queryWrapper = new QueryWrapper<>();
		if (code != null) queryWrapper.like("code", code);
		queryWrapper.orderByAsc("sort");
		List<DatasourceEntity> lists = datasourceService.list(queryWrapper);
		List<DatasourceVO> datasourceList = DatasourceWrapper.build().listVO(lists);

		for (DatasourceVO datasource : datasourceList) {
			// 行情源连接状态
			IDsMarketService dsMarketService = datasourceService.getDsMarketService(datasource.getDsType());
			Boolean connect = dsMarketService.isConnect(datasource.getCode());
			datasource.setConnectStatus(connect ? ConnectStatus.CONNECTING : ConnectStatus.DISCONNECT);
		}
		return R.data(datasourceList);
	}

	/**
	 * 行情源配置 新增或修改
	 */
	@ApiLog(value = "行情数据源-新增或修改")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('market:dataSource:submit')")
	@ApiOperation(value = "行情源配置-新增或修改", notes = "传入datasource")
	public R submit(@Valid @RequestBody DatasourceSubmitVO datasourceSubmit) {
		return R.status(datasourceService.updateDsConf(datasourceSubmit));
	}

	/**
	 * 行情源配置 删除
	 */
	@ApiLog(value = "行情数据源-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 25)
	@PreAuth("hasPermission('market:dataSource:remove')")
	@ApiOperation(value = "行情源配置-删除", notes = "传入datasource")
	public R remove(@ApiParam(value = "主键ID", required = true) @RequestParam Long id) {
		return R.status(datasourceService.removeDs(id));
	}

	/**
	 * 行情数据源 启用/禁用
	 */
	@ApiLog(value = "行情数据源-启用/禁用")
	@PostMapping("/status")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('market:dataSource:status')")
	@ApiOperation(value = "行情数据源-启用/禁用", notes = "传入id,status")
	public R status(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id,
					@ApiParam(value = "状态", required = true) @NotNull @RequestParam UsableStatus status) {
		return R.status(datasourceService.updateStatus(id, status));
	}

	/**
	 * 行情数据源 排序
	 */
	@ApiLog(value = "行情数据源-排序")
	@PostMapping("/sort")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('market:dataSource:sort')")
	@ApiOperation(value = "行情数据源-排序", notes = "传入id,status")
	public R sort(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam String ids) {
		return R.status(datasourceService.updateSort(ids));
	}

	/**
	 * 行情数据源 查询超时时间
	 */
	@PostMapping("/getTimeout")
	@ApiOperationSupport(order = 100)
	@PreAuth("hasPermission('market:dataSource:getTimeout')")
	@ApiOperation(value = "行情数据源-查询超时时间", notes = "传入null")
	public R<Long> getTimeout() {
		return R.data(datasourceService.getTimeout());
	}

	/**
	 * 行情数据源 设置超时时间
	 */
	@ApiLog(value = "行情数据源-设置超时时间")
	@PostMapping("/setTimeout")
	@ApiOperationSupport(order = 110)
	@PreAuth("hasPermission('market:dataSource:setTimeout')")
	@ApiOperation(value = "行情数据源-设置超时时间", notes = "传入timeout")
	public R setTimeout(@ApiParam(value = "超时时间", required = true) @NotNull @RequestParam Long timeout) {
		R<Boolean> setTimeoutR = sysClient.setParamValue("market.datasource.timeout", String.valueOf(timeout));
		return R.status(setTimeoutR.isSuccess());
	}

	/**
	 * 行情源订阅别名 订阅别名列表
	 */
	@GetMapping("/subAlias/list")
	@ApiOperationSupport(order = 200)
	@PreAuth("hasPermission('market:dataSource:subAlias:list')")
	@ApiOperation(value = "行情数据源-订阅别名列表", notes = "传入dsId")
	public R<List<DatasourceSubAliasVO>> list(@ApiParam(value = "行情源ID", required = true) @RequestParam Long dsId) {
		List<DatasourceSubAliasEntity> datasourceList = datasourceSubAliasService.list(new QueryWrapper<DatasourceSubAliasEntity>().eq("datasource_id", dsId));
		return R.data(DatasourceSubAliasWrapper.build().listVO(datasourceList));
	}

	/**
	 * 行情源订阅别名 新增或修改
	 */
	@ApiLog(value = "行情数据源-订阅别名新增或修改")
	@PostMapping("/subAlias/submit")
	@ApiOperationSupport(order = 210)
	@PreAuth("hasPermission('market:dataSource:subAlias:submit')")
	@ApiOperation(value = "行情数据源-订阅别名新增或修改", notes = "传入datasourceSubAlias")
	public R submit(@Valid @RequestBody DatasourceSubAliasEntity datasourceSubAlias) {
		QueryWrapper<DatasourceSubAliasEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("datasource_id", datasourceSubAlias.getDatasourceId());
		queryWrapper.eq("alias", datasourceSubAlias.getAlias());
		if (datasourceSubAlias.getId() != null) queryWrapper.ne("id", datasourceSubAlias.getId());
		long count = datasourceSubAliasService.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.market_sub_alias_repeat"));

		return R.status(datasourceSubAliasService.saveOrUpdate(datasourceSubAlias));
	}

	/**
	 * 行情源订阅别名 删除
	 */
	@ApiLog(value = "行情数据源-订阅别名删除")
	@PostMapping("/subAlias/remove")
	@ApiOperationSupport(order = 220)
	@PreAuth("hasPermission('market:dataSource:subAlias:remove')")
	@ApiOperation(value = "行情数据源-订阅别名删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(datasourceSubAliasService.removeByIds(Func.toLongList(ids)));
	}
}
