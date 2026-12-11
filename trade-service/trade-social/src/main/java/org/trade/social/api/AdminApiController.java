package org.trade.social.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.LeadEntity;
import org.trade.social.mapper.OtherMapper;
import org.trade.social.service.*;
import org.trade.social.vo.admin.*;
import org.trade.social.vo.detail.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@RequestMapping("socialApi/admin")
@Tag(name = "后台跟单管理")
public class AdminApiController {

    @Autowired
    private ILeadService leadService;
    @Autowired
    private IFollowerService followerService;
	@Autowired
	private OtherMapper otherMapper;
    @Autowired
    private IApplicationService applicationService;
    @Autowired
    private IFollowerOrdersService followerOrdersService;

    @Autowired
    private ILeadOrdersService leadOrdersService;
    @Autowired
    private ITradeAccountEarningService tradeAccountEarningService;

    @GetMapping("/page")
    @ApiOperationSupport(order = 3)
    @Operation(summary = "带单项目", description = "")
    public R<IPage<LeadProjectVO>> listLeadProject(Query query, LeadProjectQuery leadProjectQuery) {
        IPage<LeadProjectVO> pages = leadService.listLeadProject(Condition.getPage(query), leadProjectQuery);
        return R.data(pages);
    }

    @Operation(summary = "获取带单人其他账户带单")
    @GetMapping("/list_leads")
    public R<List<LeadVO>> listLead(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity lead = leadService.getById(leadId);
        if (lead == null) {
            return R.data(java.util.Collections.emptyList());
        }

        List<LeadEntity> leadEntities = leadService.list(new QueryWrapper<LeadEntity>().eq("client_id", lead.getClientId())
                .eq("open_flag", FlagEnum.TRUE.getValue()).eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue()).eq("enabled_flag", FlagEnum.FALSE.getValue()));
		Set<Long> ids = leadEntities.stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());
		List<AccountGroupEntity> accountGroupEntities = ids.isEmpty() ? java.util.Collections.emptyList() : otherMapper.listAccountGroupByIds(ids);
		Map<Long, AccountGroupEntity> accountGroupEntityMap = accountGroupEntities.stream().collect(Collectors.toMap(AccountGroupEntity::getId, entity -> entity));


		List<LeadVO> leadVOS = new ArrayList<>();
        for (LeadEntity leadEntity : leadEntities) {
            LeadVO leadVO = new LeadVO();
            leadVO.setLeadId(leadEntity.getId());
            leadVO.setProjectName(leadEntity.getProjectName());
            leadVO.setTradeAccountId(leadEntity.getTradeAccountId());
            leadVO.setGroupName(leadEntity.getAccountGroupName());
			AccountGroupEntity accountGroupEntity = accountGroupEntityMap.get(leadEntity.getAccountGroupId());
			if (accountGroupEntity != null) {
				leadVO.setGroupCode(accountGroupEntity.getGroupCode());
			}
            leadVOS.add(leadVO);
        }
        return R.data(leadVOS);
    }

    @Operation(summary = "带单人信息")
    @GetMapping("/lead_info")
    public R<LeadInfoVO> getLead(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity leadEntity = leadService.getById(leadId);
        if (leadEntity == null) {
            return R.fail("带单项目不存在");
        }
        LeadInfoVO vo = new LeadInfoVO();
        BeanUtils.copyProperties(leadEntity, vo);
        // Ensure unset limits/values never serialize as BladeX -1 sentinel
        if (vo.getMaxSupportCountLimit() == null || vo.getMaxSupportCountLimit() <= 0) {
            vo.setMaxSupportCountLimit(100);
        }
        if (vo.getAssetRequirementLimit() == null || vo.getAssetRequirementLimit().compareTo(BigDecimal.ZERO) < 0) {
            vo.setAssetRequirementLimit(new BigDecimal("10000"));
        }
        if (vo.getAssetScaleLimit() == null || vo.getAssetScaleLimit().compareTo(BigDecimal.ZERO) <= 0) {
            vo.setAssetScaleLimit(new BigDecimal("1000000"));
        }
        if (vo.getProfitSharingRatioLimit() == null || vo.getProfitSharingRatioLimit().compareTo(BigDecimal.ZERO) < 0) {
            vo.setProfitSharingRatioLimit(new BigDecimal("30"));
        }
        if (vo.getMaxSupportCount() == null || vo.getMaxSupportCount() < 0) {
            vo.setMaxSupportCount(0);
        }
        if (vo.getAssetRequirement() == null || vo.getAssetRequirement().compareTo(BigDecimal.ZERO) < 0) {
            vo.setAssetRequirement(BigDecimal.ZERO);
        }
        if (vo.getAssetScale() == null || vo.getAssetScale().compareTo(BigDecimal.ZERO) < 0) {
            vo.setAssetScale(BigDecimal.ZERO);
        }
        if (vo.getProfitSharingRatio() == null || vo.getProfitSharingRatio().compareTo(BigDecimal.ZERO) < 0) {
            vo.setProfitSharingRatio(BigDecimal.ZERO);
        }
        AccountGroupEntity accountGroupEntity = otherMapper.getAccountGroupById(leadEntity.getAccountGroupId());
        if (accountGroupEntity != null) {
            vo.setGroupCode(accountGroupEntity.getGroupCode());
        }
        return R.data(vo);
    }

    @Operation(summary = "带单项目-启用/或禁用")
    @PostMapping("/edit_enabled_switch")
    public R editEnabledSwitch(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId, @Parameter(description = "启用或禁用 1=禁用   0=启用", required = true) @NotNull @RequestParam Integer enabledFlag) {
        if (FlagEnum.isTrue(enabledFlag)) {
            return R.status(leadService.enabled(leadId));
        } else {
            return R.status(leadService.open(leadId));
        }
    }


    @GetMapping("/in_progress_bag")
    @Operation(summary = "带单项目-查询是否有持仓订单")
    public R<Boolean> getLeadBagOrder(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.getLeadBagOrder(leadId));
    }

    @Operation(summary = "带单项目-自动平仓")
    @GetMapping("/lead_auto_close_position")
    public R<Boolean> leadAutoClosePosition(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.autoClosePosition(leadId));
    }


    @PostMapping("/settings")
    @Operation(summary = "带单项目-带单人设置")
    public R editSettings(@Valid @RequestBody LeadProjectSettingVO vo) {
        return R.status(leadService.settingLimit(vo));
    }


    @GetMapping("/statistics")
    @Operation(summary = "带单人-带单表现")
    public R<LeadStatisticsVO> getLeadStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                 @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                 @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/profit_statistics")
    @Operation(summary = "带单人-累计盈亏")
    public R<LeadProfitStatisticsVO> getProfitStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                         @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                         @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadProfitStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/symbol_statistics")
    @Operation(summary = "带单人-交易偏好")
    public R<List<SymbolStatisticsVO>> getSymbolStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                           @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                           @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadSymbolStatistics(id, startDatetime, endDatetime));
    }

    @PostMapping("/audit")
    @Operation(summary = "带单人-审核")
    public R audit(@RequestBody AuditParam param) {
        return R.status(leadService.audit(param));
    }


/*	@GetMapping("/current_follow_user")
	@Operation(summary = "带单人-当前跟单用户")
	public R<List<SocialInProgressUserVO>> listFollowInProgressUser(Long leadId) {
		return R.data(followerService.listFollowInProgressUser(leadId));
	}
	@GetMapping("/history_follow_user")
	@Operation(summary = "带单人-历史跟单用户")
	public R<List<SocialHistoryUserVO>> listFollowHistoryUser(Long leadId) {
		return R.data(followerService.listFollowHistoryUser(leadId));
	}*/


    @Operation(summary = "跟单人-结束跟单")
    @GetMapping("/close")
    public R close(@Parameter(description = "跟单人Id", required = true) @NotNull @RequestParam Long followerId) {
        return R.status(followerService.close(followerId));
    }

    @Operation(summary = "跟单人-自动平仓")
    @GetMapping("/follow_auto_close_position")
    public R<Boolean> followAutoClosePosition(
            @Parameter(description = "跟单人Id") @RequestParam(required = false) Long followerId,
            @Parameter(description = "兼容旧参数名") @RequestParam(required = false) Long leadId) {
        Long targetId = followerId != null ? followerId : leadId;
        if (targetId == null) {
            return R.fail("缺少跟单人Id");
        }
        return R.data(followerService.autoClosePosition(targetId));
    }


    @GetMapping("/current_lead_order")
    @Operation(summary = "带单人-当前仓位")
    public R<IPage<LeadBagOrderVO>> listBagOrders(Query query, Long leadId) {
        return R.data(leadOrdersService.listBagOrders(Condition.getPage(query), leadId));
    }

    @GetMapping("/history_lead_order")
    @Operation(summary = "带单人-历史仓位")
    public R<IPage<HistoryOrderVO>> listHistoryOrders(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(leadOrdersService.listHistoryOrders(page, leadId)));
    }

    @GetMapping("/lead_profit_sharing")
    @Operation(summary = "带单人-分润")
    public R<List<ProfitSharingVO>> listProfitSharing(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(applicationService.listProfitSharing(page, leadId));
    }

    @GetMapping("/lead_profit_sharing_detail")
    @Operation(summary = "带单人-分润详情")
    public R<List<ProfitSharingDetailVO>> listProfitSharingDetail(Query query, Long leadId, LocalDate date) {
        IPage page = Condition.getPage(query);
        return R.data(applicationService.listProfitSharingDetail(page, leadId, date));
    }

    @Operation(summary = "跟单人-当前跟单")
    @GetMapping("/current_follower_order")
    public R<List<FollowerBagOrderVO>> listBagOrders(Query query, FollowerBagOrderQuery followerBagOrderQuery) {
        IPage page = Condition.getPage(query);
        return R.data(followerOrdersService.listBagOrders(page, followerBagOrderQuery));
    }


    @Operation(summary = "跟单人-历史跟单")
    @GetMapping("/history_follower_order")
    public R<List<FollowerHistoryOrderVO>> listHistoryFollowerOrders(Query query, FollowerHistoryOrderQuery followerHistoryOrderQuery) {
        IPage page = Condition.getPage(query);
        return R.data(followerOrdersService.listHistoryOrders(page, followerHistoryOrderQuery));
    }
}
