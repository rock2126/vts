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
package org.trade.agent.client;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.SubCommissionRecordsDTO;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.vo.CommissionRecordsCountVO;
import org.trade.agent.vo.CommissionRecordsVO;

import java.util.List;

/**
 * 代理商返佣记录表 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("agent/commissionRecords")
@Api(value = "代理商后台返佣记录", tags = "代理商后台返佣记录")
public class ClientCommissionRecordsController extends BladeController {

	private final ICommissionRecordsService commissionRecordsService;


	/**
	 * 代理商返佣记录表 自定义分页
	 */
	@GetMapping("/commissionRecordsPage")
	@ApiOperation(value = "代理商返佣记录", notes = "传入commissionRecords")
	public R<IPage<CommissionRecordsVO>> page(CommissionRecordsDTO commissionRecordsDTO, Query query) {
		commissionRecordsDTO.setSourceType(SourceEnum.AGENT);
		IPage<CommissionRecordsVO> pages = commissionRecordsService.selectCommissionRecordsPage(Condition.getPage(query), commissionRecordsDTO);
		return R.data(pages);
	}


	@GetMapping("/commissionRecordsCount")
	@ApiOperation(value = "返佣统计", notes = "传入commissionRecords")
	public R<CommissionRecordsCountVO> commissionRecordsCount(CommissionRecordsDTO commissionRecordsDTO, Query query) {
		commissionRecordsDTO.setSourceType(SourceEnum.AGENT);
		CommissionRecordsCountVO commissionRecordsCountVO = commissionRecordsService.commissionRecordsCount(commissionRecordsDTO);
		return R.data(null == commissionRecordsCountVO ? new CommissionRecordsCountVO() : commissionRecordsCountVO);
	}

}
