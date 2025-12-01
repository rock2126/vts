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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.dto.EmailChannelAddDTO;
import org.springblade.plugin.email.dto.EmailChannelDTO;
import org.springblade.plugin.email.dto.EmailChannelUpdateDTO;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.service.IEmailChannelService;
import org.springblade.plugin.email.vo.EmailChannelVO;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("emailApi/emailChannel")
@Api(value = "邮箱通道", tags = "邮箱通道")
public class EmailChannelApiController extends BladeController {

	private final IEmailChannelService emailChannelService;


	@GetMapping("/detail")
	@ApiOperation(value = "邮箱通道详情", notes = "传入ID")
	public R<EmailChannelVO> detail(@ApiParam(value = "邮箱通道ID", required = true) @RequestParam String id) {
		QueryWrapper<EmailChannel> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", Long.parseLong(id));
		EmailChannel detail = emailChannelService.getOne(queryOneWrapper);
		EmailChannelVO emailChannelVO = new EmailChannelVO();
		BeanUtils.copyProperties(detail, emailChannelVO);
		return R.data(emailChannelVO);
	}

	@GetMapping("/list")
	@ApiOperation(value = "邮箱通道-分页", notes = "传入邮件通道发送对象")
	public R<IPage<EmailChannelVO>> page(EmailChannelDTO emailSendRecordDTO, Query query) {
		IPage<EmailChannelVO> pages = emailChannelService.selectEmailChannelPage(Condition.getPage(query), emailSendRecordDTO);
		return R.data(pages);
	}

	@PostMapping("/updateStatus")
	@ApiOperation(value = "邮箱通道-停用启用", notes = "传入状态枚举")
	public R updateStatus(@Valid @RequestBody EmailChannelUpdateDTO emailChannelUpdateDTO) {
	     return R.status(emailChannelService.updateStatus(emailChannelUpdateDTO));
	}



	@PostMapping("/saveOrUpdate")
	@ApiOperation(value = "新建修改邮件通道", notes = "传入emailChannelAddDTO")
	public R saveOrUpdate(@Valid @RequestBody EmailChannelAddDTO emailChannelAddDTO) {
		return R.status(emailChannelService.saveOrUpdate(emailChannelAddDTO));
	}




	@PostMapping("/remove")
	@ApiOperation(value = "邮箱通道-删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(emailChannelService.removeByIds(Func.toLongList(ids)));
	}

}
