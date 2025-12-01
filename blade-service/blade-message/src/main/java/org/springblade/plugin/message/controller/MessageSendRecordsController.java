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
import org.springblade.plugin.message.dto.MessageSendRecordAddDTO;
import org.springblade.plugin.message.dto.MessageSendRecordDTO;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.service.IMessageSendRecordsService;
import org.springblade.plugin.message.vo.MessageSendRecordsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("message/messageSend")
@Api(value = "发送站内信", tags = "发送站内信")
public class MessageSendRecordsController extends BladeController {

	private final IMessageSendRecordsService messageSendRecordsService;


	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "站内信发送记录详情", notes = "传入ID")
	public R<MessageSendRecordsVO> detail(@ApiParam(value = "发送站内信ID", required = true) @RequestParam Long id) {
		QueryWrapper<MessageSendRecordsEntity> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", id);
		MessageSendRecordsEntity detail = messageSendRecordsService.getOne(queryOneWrapper);
		MessageSendRecordsVO messageSendRecordsVO = new MessageSendRecordsVO();
		BeanUtils.copyProperties(detail, messageSendRecordsVO);
		return R.data(messageSendRecordsVO);
	}


	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "发送站内信-分页", notes = "传入站内信对象")
	public R<IPage<MessageSendRecordsVO>> page(MessageSendRecordDTO messageSendRecordDTO, Query query) {
		IPage<MessageSendRecordsVO> pages = messageSendRecordsService.selectMessageSendRecordsPage(Condition.getPage(query), messageSendRecordDTO);
		return R.data(pages);
	}



	@PostMapping("/save")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新建站内信-新增", notes = "传入messageSendRecordAddDTO")
	public R save(@Valid @RequestBody MessageSendRecordAddDTO messageSendRecordAddDTO) {
		return R.status(messageSendRecordsService.saveOrUpdate(messageSendRecordAddDTO));
	}

	/**
	 * 消息模版 删除
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "站内信发送记录-删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(messageSendRecordsService.removeByIds(Func.toLongList(ids)));
	}

}
