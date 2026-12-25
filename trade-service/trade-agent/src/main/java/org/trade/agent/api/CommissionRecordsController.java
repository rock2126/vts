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
package org.trade.agent.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.CommissionRecordsDTO;
import org.trade.agent.dto.SubCommissionRecordsDTO;
import org.trade.agent.dto.SubUsersDTO;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.trade.agent.enums.SourceEnum;
import org.trade.agent.excel.CommissionRecordsExcel;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.vo.CommissionRecordsCountVO;
import org.trade.agent.vo.CommissionRecordsVO;
import org.trade.agent.vo.SubUserListVO;
import org.trade.agent.wrapper.CommissionRecordsWrapper;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 代理商返佣记录表 控制器
 *
 * @author BladeX
 * @since 2025-04-09
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("agentApi/commissionRecords")
@Tag(name = "运营后台返佣记录")
public class CommissionRecordsController extends BladeController {

	private final ICommissionRecordsService commissionRecordsService;


	@GetMapping("/page")
	@Operation(summary = "返佣记录分页", description = "传入commissionRecords")
	public R<IPage<CommissionRecordsVO>> page(CommissionRecordsDTO commissionRecordsDTO, Query query) {
		commissionRecordsDTO.setSourceType(SourceEnum.MANAGER);
		IPage<CommissionRecordsVO> pages = commissionRecordsService.selectCommissionRecordsPage(Condition.getPage(query), commissionRecordsDTO);
		return R.data(pages);
	}

	@GetMapping("/commissionRecordsCount")
	@Operation(summary = "代理商返佣统计", description = "传入commissionRecords")
	public R<CommissionRecordsCountVO> commissionRecordsCount(CommissionRecordsDTO commissionRecordsDTO, Query query) {
		commissionRecordsDTO.setSourceType(SourceEnum.MANAGER);
		CommissionRecordsCountVO commissionRecordsCountVO = commissionRecordsService.commissionRecordsCount(commissionRecordsDTO);
		return R.data(commissionRecordsCountVO);
	}

	@GetMapping("/subUserList")
	@Operation(summary = "代理商名下返佣记录列表", description = "传入subCommissionRecordsDTO")
	public R<List<CommissionRecordsVO>> subUserList(SubCommissionRecordsDTO subCommissionRecordsDTO) {
		return R.data(commissionRecordsService.subUserList(subCommissionRecordsDTO));
	}

}
