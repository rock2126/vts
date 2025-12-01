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
package org.trade.crm.client;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.entity.Dict;
import org.springblade.system.entity.DictBiz;
import org.springblade.system.feign.IDictBizClient;
import org.springblade.system.feign.IDictClient;
import org.springblade.system.feign.ISysClient;
import org.springblade.system.vo.DictBizVO;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.vo.KeyValueVO;
import org.trade.crm.vo.detail.ClientGroupDetailVO;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 公开参数 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmClient/public")
@Api(value = "公开参数", tags = "公开参数接口")
public class ParamPublicApiController {

	private final IDictClient dictClient;
	private final IDictBizClient dictBizClient;
	private final ISysClient sysClient;
	private final IClientGroupService clientGroupService;
//	private final RabbitTemplate rabbitTemplate;

	/**
	 * 获取系统字典
	 */
	@GetMapping("/dict/{code}")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "获取系统字典", notes = "传入")
	public R<List<KeyValueVO>> dict(@PathVariable("code") String code) {
		R<List<Dict>> dictListR = dictClient.getList(code);
		Assert.isTrue(dictListR.isSuccess() && dictListR.getData()!=null, I18nUtil.language("validate.not_null", "dictListR"));
		List<Dict> dataList = dictListR.getData();
		List<KeyValueVO> kvList = dataList.stream().map(res -> new KeyValueVO(res.getDictKey(), res.getDictValue())).collect(Collectors.toList());
		return R.data(kvList);
	}

	/**
	 * 获取业务字典
	 */
	@GetMapping("/dictBiz/{code}")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "获取业务字典", notes = "传入")
	public R<List<KeyValueVO>> dictBiz(@PathVariable("code") String code) {
		R<List<DictBiz>> dictBizListR = dictBizClient.getList(code);
		Assert.isTrue(dictBizListR.isSuccess() && dictBizListR.getData()!=null, I18nUtil.language("validate.not_null", "dictBizListR"));
		List<DictBiz> dataList = dictBizListR.getData();
		List<KeyValueVO> kvList = dataList.stream().map(res -> new KeyValueVO(res.getDictKey(), res.getDictValue())).collect(Collectors.toList());
		return R.data(kvList);
	}

	/**
	 * 获取业务字典树
	 * @param code
	 * @return
	 */
	@GetMapping("/dictionaryTree/{code}")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "获取业务字典树", notes = "获取业务字典树")
	public R<List<DictBizVO>> dictionaryTree(@PathVariable("code") String code) {
		return dictBizClient.dictionaryTree(code);
	}

	/**
	 * 获取参数配置
	 */
	@GetMapping("/param/{code}")
	@ApiOperationSupport(order = 30)
	@ApiOperation(value = "获取参数配置", notes = "传入")
	public R<String> param(@PathVariable("code") String code) {
		Assert.isTrue(code.substring(0, 5).equals("trade"), I18nUtil.language("param.not_null"));
		R<String> paramValue = sysClient.getParamValue(code);
		return paramValue;
	}

	/**
	 * 获取国家信息
	 */
	@GetMapping("/countryList")
	@ApiOperationSupport(order = 40)
	@ApiOperation(value = "获取国家信息", notes = "传入")
	public R<List<CountryEntity>> countryList() {
		R<List<CountryEntity>> paramValue = sysClient.getCountryList();
		return paramValue;
	}

	/**
	 * 获取客户组信息
	 */
	@GetMapping("/clientGroup/{code}")
	@ApiOperationSupport(order = 40)
	@ApiOperation(value = "获取客户组信息", notes = "传入识别码")
	public R<ClientGroupDetailVO> clientGroup(@PathVariable("code") String code) {
		return R.data(clientGroupService.getByCode(code));
	}

//	/**
//	 * 测试国际化
//	 */
//	@GetMapping("/test/i18n")
//	@ApiOperationSupport(order = 30)
//	@ApiOperation(value = "测试国际化", notes = "传入null")
//	public R<String> i18n(@ApiParam(value = "key", required = true) @NotNull(message = "{param.not_null}") @RequestParam String key) {
//		return R.data(I18nUtil.language(key));
//	}
}
