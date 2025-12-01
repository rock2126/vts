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
package org.springblade.resource.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.secure.BladeUser;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.resource.entity.WebsiteEntity;
import org.springblade.resource.vo.WebsiteVO;
import org.springblade.resource.wrapper.WebsiteWrapper;
import org.springblade.resource.service.IWebsiteService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.constant.BladeConstant;
import springfox.documentation.annotations.ApiIgnore;
import java.util.Map;
import java.util.List;
import javax.servlet.http.HttpServletResponse;

/**
 * StelluX网站内容 控制器
 *
 * @author BladeX
 * @since 2025-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("stellux/website")
@Api(value = "StelluX网站内容", tags = "StelluX网站内容接口")
public class WebsiteController extends BladeController {

	private final IWebsiteService websiteService;

	/**
	 * StelluX网站内容 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入website")
	public R<WebsiteVO> detail(WebsiteEntity website) {
		WebsiteEntity detail = websiteService.getOne(Condition.getQueryWrapper(website));
		return R.data(WebsiteWrapper.build().entityVO(detail));
	}
	/**
	 * StelluX网站内容 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入website")
	public R<IPage<WebsiteVO>> list(@ApiIgnore @RequestParam Map<String, Object> website, Query query) {
		QueryWrapper<WebsiteEntity> queryWrapper = Condition.getQueryWrapper(website, WebsiteEntity.class);
		queryWrapper.orderByDesc("create_time");
		IPage<WebsiteEntity> pages = websiteService.page(Condition.getPage(query), queryWrapper);
		return R.data(WebsiteWrapper.build().pageVO(pages));
	}

	/**
	 * StelluX网站内容 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入website")
	public R<IPage<WebsiteVO>> page(WebsiteVO website, Query query) {
		IPage<WebsiteVO> pages = websiteService.selectWebsitePage(Condition.getPage(query), website);
		return R.data(pages);
	}

	/**
	 * StelluX网站内容 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入website")
	public R save(@Valid @RequestBody WebsiteEntity website) {
		return R.status(websiteService.save(website));
	}

	/**
	 * StelluX网站内容 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入website")
	public R update(@Valid @RequestBody WebsiteEntity website) {
		return R.status(websiteService.updateById(website));
	}

	/**
	 * StelluX网站内容 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入website")
	public R submit(@Valid @RequestBody WebsiteEntity website) {
		return R.status(websiteService.saveOrUpdate(website));
	}

	/**
	 * StelluX网站内容 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(websiteService.removeByIds(Func.toLongList(ids)));
	}

}
