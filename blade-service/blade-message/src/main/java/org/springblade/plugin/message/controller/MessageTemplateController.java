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
package org.springblade.plugin.message.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.message.dto.MessageTemplateDTO;
import org.springblade.plugin.message.dto.MessageTemplateLanguageDTO;
import org.springblade.plugin.message.dto.MessageTemplateQueryDTO;
import org.springblade.plugin.message.dto.MessageTemplateUpdateDTO;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.mapper.MessageTemplateLanguageMapper;
import org.springblade.plugin.message.service.IMessageTemplateService;
import org.springblade.plugin.message.vo.MessageTemplateLanguageVO;
import org.springblade.plugin.message.vo.MessageTemplateVO;
import org.springblade.plugin.message.wrapper.MessageTemplateWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 消息模版 控制器
 *
 * @author trade
 * @since 2024-09-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("message/messageTemplate")
@Api(value = "消息模版", tags = "消息模版接口")
public class MessageTemplateController extends BladeController {

	private final IMessageTemplateService messageTemplateService;

	private final MessageTemplateLanguageMapper messageTemplateLanguageMapper;

	/**
	 * 消息模版 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "消息模版-详情", notes = "传入消息模板ID")
	public R<MessageTemplateVO> detail(@ApiParam(value = "消息模板ID", required = true) @RequestParam Long id) {
		QueryWrapper<MessageTemplateEntity> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", id);
		MessageTemplateEntity detail = messageTemplateService.getOne(queryOneWrapper);
		MessageTemplateVO messageTemplateVO = new MessageTemplateVO();
		BeanUtils.copyProperties(detail, messageTemplateVO);
		QueryWrapper<MessageTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("template_id", detail.getId());
		List<MessageTemplateLanguageVO> messageTemplateLanguageVOList = new ArrayList<>();
		List<MessageTemplateLanguageEntity> messageTemplateLanguageEntityList = messageTemplateLanguageMapper.selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(messageTemplateLanguageEntityList)) {
			messageTemplateLanguageEntityList.forEach(messageTemplateLanguageEntity -> {
				MessageTemplateLanguageVO messageTemplateLanguageVO = new MessageTemplateLanguageVO();
				BeanUtils.copyProperties(messageTemplateLanguageEntity, messageTemplateLanguageVO);
				messageTemplateLanguageVOList.add(messageTemplateLanguageVO);
			});
			messageTemplateVO.setMessageTemplateLanguageVOList(messageTemplateLanguageVOList);
		}
		return R.data(messageTemplateVO);
	}


	/**
	 * 消息模版 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消息模版-分页", notes = "传入messageTemplate")
	public R<IPage<MessageTemplateVO>> list(MessageTemplateQueryDTO messageTemplateQueryDTO, Query query) {
		IPage<MessageTemplateVO> pages = messageTemplateService.selectMessageTemplatePage(Condition.getPage(query), messageTemplateQueryDTO);
		return R.data(pages);
	}

//	/**
//	 * 消息模版 自定义分页
//	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@ApiOperation(value = "消息模版-自定义分页", notes = "传入messageTemplate")
//	public R<IPage<MessageTemplateVO>> page(MessageTemplateVO messageTemplate, Query query) {
//		IPage<MessageTemplateVO> pages = messageTemplateService.selectMessageTemplatePage(Condition.getPage(query), messageTemplate);
//		return R.data(pages);
//	}

//	/**
//	 * 消息模版 新增
//	 */
//	@PostMapping("/save")
//	@ApiOperationSupport(order = 4)
//	@ApiOperation(value = "消息模版-新增", notes = "传入messageTemplate")
//	public R save(@Valid @RequestBody MessageTemplateEntity messageTemplate) {
//		return R.status(messageTemplateService.save(messageTemplate));
//	}

//	/**
//	 * 消息模版 修改
//	 */
//	@PostMapping("/update")
//	@ApiOperationSupport(order = 5)
//	@ApiOperation(value = "消息模版-修改", notes = "传入messageTemplate")
//	public R update(@Valid @RequestBody MessageTemplateEntity messageTemplate) {
//		return R.status(messageTemplateService.updateById(messageTemplate));
//	}

	/**
	 * 消息模版 新增或修改
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "消息模版-新增或修改", notes = "传入messageTemplate")
	public R submit(@Valid @RequestBody MessageTemplateDTO messageTemplateDTO) {
		return R.status(messageTemplateService.saveOrUpdate(messageTemplateDTO));
	}

	/**
	 * 消息模版 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "消息模版-删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(messageTemplateService.removeByIds(Func.toLongList(ids)));
	}

	@PostMapping("/updateSwitch")
	@ApiOperation(value = "发送开关", notes = "传入开关状态true false")
	public R updateSwitch(@Valid @RequestBody MessageTemplateUpdateDTO messageTemplateUpdateDTO) {
		return R.status(messageTemplateService.updateSwitch(messageTemplateUpdateDTO));
	}

}
