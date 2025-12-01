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
package org.springblade.resource.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.resource.entity.WebsiteEntity;
import org.springblade.resource.service.IWebsiteService;
import org.springblade.resource.vo.WebsiteVO;
import org.springblade.resource.wrapper.WebsiteWrapper;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 公开接口 控制器
 *
 * @author trade
 * @since 2024-05-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("resource/public")
@Api(value = "公开接口", tags = "公开接口接口")
public class PublicApiController {

	private final IWebsiteService websiteService;

	/**
	 * 获取StelluX网站文章 详情
	 */
	@GetMapping("/stellux/website/{id}")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "获取StelluX网站文章详情", notes = "传入id")
	public R<WebsiteVO> detail(@PathVariable("id") Long id) {
		WebsiteEntity detail = websiteService.getById(id);
		return R.data(WebsiteWrapper.build().entityVO(detail));
	}

	/**
	 * 获取StelluX网站文章 列表
	 */
	@GetMapping("/stellux/website/list")
	@ApiOperationSupport(order = 20)
	@ApiOperation(value = "获取StelluX网站文章列表", notes = "传入")
	public R<IPage<WebsiteVO>> list(@ApiIgnore @RequestParam Map<String, Object> website, Query query) {
		QueryWrapper<WebsiteEntity> queryWrapper = Condition.getQueryWrapper(website, WebsiteEntity.class);
		queryWrapper.select(WebsiteEntity.class, info -> !"content_en".equals(info.getColumn()) && !"content_cn".equals(info.getColumn()));
		queryWrapper.orderByDesc("send_time");
		IPage<WebsiteEntity> pages = websiteService.page(Condition.getPage(query), queryWrapper);
		return R.data(WebsiteWrapper.build().pageVO(pages));
	}

}
