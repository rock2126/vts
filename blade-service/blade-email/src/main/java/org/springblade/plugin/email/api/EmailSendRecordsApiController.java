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
package org.springblade.plugin.email.api;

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
import org.springblade.plugin.email.dto.EmailSendRecordAddDTO;
import org.springblade.plugin.email.dto.EmailSendRecordDTO;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;
import org.springblade.plugin.email.service.IEmailSendRecordsService;
import org.springblade.plugin.email.vo.EmailSendRecordsVO;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("emailApi/emailSend")
@Api(value = "发送邮件", tags = "发送邮件")
public class EmailSendRecordsApiController extends BladeController {

	private final IEmailSendRecordsService emailSendRecordsService;


	@GetMapping("/detail")
	@ApiOperation(value = "站内信发送记录详情", notes = "传入ID")
	public R<EmailSendRecordsVO> detail(@ApiParam(value = "发送站内信ID", required = true) @RequestParam Long id) {
		QueryWrapper<EmailSendRecordsEntity> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", id);
		EmailSendRecordsEntity detail = emailSendRecordsService.getOne(queryOneWrapper);
		EmailSendRecordsVO emailSendRecordsVO = new EmailSendRecordsVO();
		BeanUtils.copyProperties(detail, emailSendRecordsVO);
		return R.data(emailSendRecordsVO);
	}


	@GetMapping("/list")
	@ApiOperation(value = "发送邮件-分页", notes = "传入邮件发送对象")
	public R<IPage<EmailSendRecordsVO>> page(EmailSendRecordDTO emailSendRecordDTO, Query query) {
		IPage<EmailSendRecordsVO> pages = emailSendRecordsService.selectEmailSendRecordsPage(Condition.getPage(query), emailSendRecordDTO);
		return R.data(pages);
	}



	@PostMapping("/save")
	@ApiOperation(value = "新建邮件-新增", notes = "传入emailSendRecordAddDTO")
	public R save(@Valid @RequestBody EmailSendRecordAddDTO emailSendRecordAddDTO) {
		return R.status(emailSendRecordsService.saveOrUpdate(emailSendRecordAddDTO));
	}

	/**
	 * 消息模版 删除
	 */
	@PostMapping("/remove")
	@ApiOperation(value = "邮件发送记录-删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(emailSendRecordsService.removeByIds(Func.toLongList(ids)));
	}

}
