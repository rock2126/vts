package org.trade.follow.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.follow.constants.FlagEnum;
import org.trade.follow.constants.LeadAuditStatusEnum;
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.mapper.OtherMapper;
import org.trade.follow.service.*;
import org.trade.follow.vo.admin.*;
import org.trade.follow.vo.detail.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@RequestMapping("followApi/admin")
@Api(value = "跟单模块", tags = "后台跟单管理")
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
    @ApiOperation(value = "带单项目", notes = "")
    public R<IPage<LeadProjectVO>> listLeadProject(Query query, LeadProjectQuery leadProjectQuery) {
        IPage<LeadProjectVO> pages = leadService.listLeadProject(Condition.getPage(query), leadProjectQuery);
        return R.data(pages);
    }

    @ApiOperation(value = "获取带单人其他账户带单")
    @GetMapping("/list_leads")
    public R<List<LeadVO>> listLead(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity lead = leadService.getById(leadId);

        List<LeadEntity> leadEntities = leadService.list(new QueryWrapper<LeadEntity>().eq("client_id", lead.getClientId())
                .eq("open_flag", FlagEnum.TRUE.getValue()).eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue()).eq("enabled_flag", FlagEnum.FALSE.getValue()));
		Set<Long> ids = leadEntities.stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());
		List<AccountGroupEntity> accountGroupEntities = otherMapper.listAccountGroupByIds(ids);
		Map<Long, AccountGroupEntity> accountGroupEntityMap = accountGroupEntities.stream().collect(Collectors.toMap(AccountGroupEntity::getId, entity -> entity));


		List<LeadVO> leadVOS = new ArrayList<>();
        for (LeadEntity leadEntity : leadEntities) {
            LeadVO leadVO = new LeadVO();
            leadVO.setLeadId(leadEntity.getId());
            leadVO.setProjectName(leadEntity.getProjectName());
            leadVO.setTradeAccountId(leadEntity.getTradeAccountId());
            leadVO.setGroupName(leadVO.getGroupName());
			AccountGroupEntity accountGroupEntity = accountGroupEntityMap.get(leadEntity.getAccountGroupId());
			leadVO.setGroupCode(accountGroupEntity.getGroupCode());
            leadVOS.add(leadVO);
        }
        return R.data(leadVOS);
    }

    @ApiOperation(value = "带单人信息")
    @GetMapping("/lead_info")
    public R<LeadInfoVO> getLead(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity leadEntity = leadService.getById(leadId);
        LeadInfoVO vo = new LeadInfoVO();
        BeanUtils.copyProperties(leadEntity, vo);
        AccountGroupEntity accountGroupEntity = otherMapper.getAccountGroupById(leadEntity.getAccountGroupId());
        vo.setGroupCode(accountGroupEntity.getGroupCode());
        return R.data(vo);
    }

    @ApiOperation(value = "带单项目-启用/或禁用")
    @PostMapping("/edit_enabled_switch")
    public R editEnabledSwitch(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId, @ApiParam(value = "启用或禁用 1=禁用   0=启用", required = true) @NotNull @RequestParam Integer enabledFlag) {
        if (FlagEnum.isTrue(enabledFlag)) {
            return R.status(leadService.enabled(leadId));
        } else {
            return R.status(leadService.open(leadId));
        }
    }


    @GetMapping("/in_progress_bag")
    @ApiOperation(value = "带单项目-查询是否有持仓订单")
    public R<Boolean> getLeadBagOrder(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.getLeadBagOrder(leadId));
    }

    @ApiOperation(value = "带单项目-自动平仓")
    @GetMapping("/lead_auto_close_position")
    public R<Boolean> leadAutoClosePosition(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.autoClosePosition(leadId));
    }


    @PostMapping("/settings")
    @ApiOperation(value = "带单项目-带单人设置")
    public R editSettings(@Valid @RequestBody LeadProjectSettingVO vo) {
        return R.status(leadService.settingLimit(vo));
    }


    @GetMapping("/statistics")
    @ApiOperation(value = "带单人-带单表现")
    public R<LeadStatisticsVO> getLeadStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                 @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                 @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/profit_statistics")
    @ApiOperation(value = "带单人-累计盈亏")
    public R<LeadProfitStatisticsVO> getProfitStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                         @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                         @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadProfitStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/symbol_statistics")
    @ApiOperation(value = "带单人-交易偏好")
    public R<List<SymbolStatisticsVO>> getSymbolStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                           @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                           @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadSymbolStatistics(id, startDatetime, endDatetime));
    }

    @PostMapping("/audit")
    @ApiOperation(value = "带单人-审核")
    public R audit(@RequestBody AuditParam param) {
        return R.status(leadService.audit(param));
    }


/*	@GetMapping("/current_follow_user")
	@ApiOperation(value = "带单人-当前跟单用户")
	public R<List<FollowInProgressUserVO>> listFollowInProgressUser(Long leadId) {
		return R.data(followerService.listFollowInProgressUser(leadId));
	}
	@GetMapping("/history_follow_user")
	@ApiOperation(value = "带单人-历史跟单用户")
	public R<List<FollowHistoryUserVO>> listFollowHistoryUser(Long leadId) {
		return R.data(followerService.listFollowHistoryUser(leadId));
	}*/


    @ApiOperation(value = "跟单人-结束跟单")
    @GetMapping("/close")
    public R close(@ApiParam(value = "跟单人Id", required = true) @NotNull @RequestParam Long followerId) {
        return R.status(followerService.close(followerId));
    }

    @ApiOperation(value = "带单项目-自动平仓")
    @GetMapping("/follow_auto_close_position")
    public R<Boolean> followAutoClosePosition(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(followerService.autoClosePosition(leadId));
    }


    @GetMapping("/current_lead_order")
    @ApiOperation(value = "带单人-当前仓位")
    public R<IPage<LeadBagOrderVO>> listBagOrders(Query query, Long leadId) {
        return R.data(leadOrdersService.listBagOrders(Condition.getPage(query), leadId));
    }

    @GetMapping("/history_lead_order")
    @ApiOperation(value = "带单人-历史仓位")
    public R<IPage<HistoryOrderVO>> listHistoryOrders(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(leadOrdersService.listHistoryOrders(page, leadId)));
    }

    @GetMapping("/lead_profit_sharing")
    @ApiOperation(value = "带单人-分润")
    public R<List<ProfitSharingVO>> listProfitSharing(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(applicationService.listProfitSharing(page, leadId));
    }

    @GetMapping("/lead_profit_sharing_detail")
    @ApiOperation(value = "带单人-分润详情")
    public R<List<ProfitSharingDetailVO>> listProfitSharingDetail(Query query, Long leadId, LocalDate date) {
        IPage page = Condition.getPage(query);
        return R.data(applicationService.listProfitSharingDetail(page, leadId, date));
    }

    @ApiOperation(value = "跟单人-当前跟单")
    @GetMapping("/current_follower_order")
    public R<List<FollowerBagOrderVO>> listBagOrders(Query query, FollowerBagOrderQuery followerBagOrderQuery) {
        IPage page = Condition.getPage(query);
        return R.data(followerOrdersService.listBagOrders(page, followerBagOrderQuery));
    }


    @ApiOperation(value = "跟单人-历史跟单")
    @GetMapping("/history_follower_order")
    public R<List<FollowerHistoryOrderVO>> listHistoryFollowerOrders(Query query, FollowerHistoryOrderQuery followerHistoryOrderQuery) {
        IPage page = Condition.getPage(query);
        return R.data(followerOrdersService.listHistoryOrders(page, followerHistoryOrderQuery));
    }
}
