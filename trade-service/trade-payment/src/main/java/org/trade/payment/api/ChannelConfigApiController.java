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
package org.trade.payment.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.trade.payment.dto.*;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.ChannelLanguageEntity;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.mapper.ChannelLanguageMapper;
import org.trade.payment.service.IChannelConfigService;
import org.trade.payment.vo.ChannelConfigDetailVO;
import org.trade.payment.vo.ChannelConfigPageVO;

import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;

/**
 * 渠道管理
 *
 * @author sam
 * @since 2024-12-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("paymentApi/channelConfig")
@Tag(name = "渠道管理")
public class ChannelConfigApiController extends BladeController {

	private final IChannelConfigService channelConfigService;

	private final com.cregis.core.client.CregisClient cregisClient;

	private final ChannelLanguageMapper channelLanguageMapper;

	/**
	 * 渠道管理配置表 自定义分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "出入金渠道管理列表-分页", description = "传入channelConfig")
	public R<IPage<ChannelConfigPageVO>> page(@Valid ChannelConfigSearchDTO channelConfigSearchDTO, Query query) {
		IPage<ChannelConfigPageVO> pages = channelConfigService.selectChannelConfigPage(Condition.getPage(query), channelConfigSearchDTO);
		return R.data(pages);
	}


	/**
	 * 渠道管理配置表 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "渠道配置详情", description = "传入渠道ID")
	public R<ChannelConfigDetailVO> detail(@Parameter(description = "渠道ID", required = true) @RequestParam Long id) {
		QueryWrapper<ChannelConfigEntity> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", id);
		ChannelConfigEntity detail = channelConfigService.getOne(queryOneWrapper);
		ChannelConfigDetailVO channelConfigDetailVO = new ChannelConfigDetailVO();
		BeanUtils.copyProperties(detail, channelConfigDetailVO);
		QueryWrapper<ChannelLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("channel_id", detail.getId());
		List<ChannelLanguageAddDTO> channelLanguageAddDTOList = new ArrayList<>();
		List<ChannelLanguageEntity> channelLanguageEntityList = channelLanguageMapper.selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(channelLanguageEntityList)) {
			channelLanguageEntityList.forEach(channelLanguageEntity -> {
				ChannelLanguageAddDTO channelLanguageAddDTO = new ChannelLanguageAddDTO();
				BeanUtils.copyProperties(channelLanguageEntity, channelLanguageAddDTO);
				channelLanguageAddDTO.setId(channelLanguageEntity.getId());
				channelLanguageAddDTOList.add(channelLanguageAddDTO);
			});
			channelConfigDetailVO.setChannelLanguageAddDTOList(channelLanguageAddDTOList);
		}
		return R.data(channelConfigDetailVO);
	}


	/**
	 * 渠道管理配置表 新增
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 3)
	@ApiLog(value = "支付渠道-新增")
	@Operation(summary = "新增", description = "channelConfigAddVO")
	public R save(@Valid @RequestBody ChannelConfigAddDTO channelConfigAddDTO) {
		return R.status(channelConfigService.saveChannelConfig(channelConfigAddDTO));
	}

	/**
	 * 渠道管理配置表 修改
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 4)
	@ApiLog(value = "支付渠道-修改")
	@Operation(summary = "修改", description = "传入channelConfig")
	public R update(@Valid @RequestBody ChannelConfigUpdateDTO channelConfigUpdateDTO) {
		return R.status(channelConfigService.updateChannelConfig(channelConfigUpdateDTO));
	}

    @GetMapping("/cregisCoins")
    @Operation(summary = "查询 Cregis 项目支持币种", description = "返回链和 Token ID，用于配置充提渠道")
    public R<com.cregis.core.model.ProjectCoins> cregisCoins(@RequestParam Long id) {
        ChannelConfigEntity channel = channelConfigService.getById(id);
        org.springframework.util.Assert.notNull(channel, "支付渠道不存在");
        org.springframework.util.Assert.hasText(channel.getChannelApiUrl(), "未配置 Cregis 项目 Base URL");
        org.springframework.util.Assert.hasText(channel.getChannelMenchantNo(), "未配置 Cregis 项目 ID");
        org.springframework.util.Assert.hasText(channel.getChannelApiKey(), "未配置 Cregis API Key");
        var result = cregisClient.listCoins(channel.getChannelApiUrl(), channel.getChannelMenchantNo(), channel.getChannelApiKey());
        org.springframework.util.Assert.isTrue(result != null && result.isOk() && result.getData() != null,
            "查询 Cregis 项目币种失败，请检查项目配置");
        return R.data(result.getData());
    }

	@PostMapping("/updateStatus")
	@ApiOperationSupport(order = 5)
	@ApiLog(value = "支付渠道-开关")
	@Operation(summary = "渠道开关", description = "传入channelConfig")
	public R updateStatus(@Valid @RequestBody ChannelStatusUpdateDTO channelStatusUpdateDTO) {
		return R.status(channelConfigService.updateStatus(channelStatusUpdateDTO));
	}



}
