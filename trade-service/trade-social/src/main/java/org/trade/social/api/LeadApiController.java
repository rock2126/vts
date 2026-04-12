package org.trade.social.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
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
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.mapper.OtherMapper;
import org.trade.social.service.*;
import org.trade.social.service.ILeadRatingService;
import org.trade.social.util.AssertUtils;
import org.trade.social.vo.admin.LeadVO;
import org.trade.social.vo.detail.*;
import org.trade.social.vo.save.LeadSaveVO;
import org.trade.social.vo.save.LeadSettingVO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@AllArgsConstructor
@RequestMapping("socialApi/lead")
@Tag(name = "带单人API接口")
public class LeadApiController {

    @Autowired
    private ILeadService leadService;
    @Autowired
    private IFollowerService followerService;

    @Autowired
    private IApplicationService applicationService;

    @Autowired
    private ILeadOrdersService leadOrdersService;
    @Autowired
    private OtherMapper otherMapper;
    @Autowired
    private ILeadRatingService leadRatingService;

    @PostMapping("/save")
    @Operation(summary = "带单人-新增")
    public R save(@Valid @RequestBody LeadSaveVO vo) {
        return R.status(leadService.create(vo));

    }

    @PostMapping("/settings")
    @Operation(summary = "带单人-设置")
    public R editSettings(@Valid @RequestBody LeadSettingVO vo) {
        return R.status(leadService.setting(vo));
    }

    @GetMapping("/detail")
    @Operation(summary = "带单人-详情")
    public R<LeadDetailVO> getDetail(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(applicationService.leadDetail(leadId));
    }

    @Operation(summary = "带单人-结束带单")
    @PostMapping("/close")
    public R close(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.status(leadService.close(leadId));
    }


    @GetMapping("/in_progress_bag")
    @Operation(summary = "带单人-查询是否有持仓订单")
    public R<Boolean> getLeadBagOrder(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.getLeadBagOrder(leadId));
    }

    @Operation(summary = "带单人-自动平仓")
    @GetMapping("/auto_close_position")
    public R<Boolean> autoClosePosition(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.autoClosePosition(leadId));
    }

    @GetMapping("/statistics")
    @Operation(summary = "带单人-带单表现")
    public R<LeadStatisticsVO> getLeadStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId,
                                                 @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                 @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadStatistics(leadId, startDatetime, endDatetime));
    }

    @GetMapping("/profit_statistics")
    @Operation(summary = "带单人-累计盈亏")
    public R<LeadProfitStatisticsVO> getProfitStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId,
                                                         @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                         @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadProfitStatistics(leadId, startDatetime, endDatetime));
    }

    @GetMapping("/symbol_statistics")
    @Operation(summary = "带单人-交易偏好")
    public R<List<SymbolStatisticsVO>> getSymbolStatistics(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                           @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                           @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadSymbolStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/discovery")
    @Operation(summary = "带单人-发现广场")
    public R<IPage<LeadPlazaVO>> getLeadPlaza(Query query, @Parameter(description = "当前交易账户", required = true) @NotNull @RequestParam Long tradeAccountId,
                                              @Parameter(description = "开始时间", required = true) @NotNull @RequestParam LocalDate startDate,
                                              @Parameter(description = "结束时间", required = true) @NotNull @RequestParam LocalDate endDate, String groupName) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.getLeadPlaza(page, tradeAccountId, startDate, endDate, groupName)));
    }


    @GetMapping("/current_lead_order")
    @Operation(summary = "带单人-当前带单")
    public R<IPage<LeadBagOrderVO>> listBagOrders(Query query, Long leadId) {
        return R.data(leadOrdersService.listBagOrders(Condition.getPage(query), leadId));
    }

    @GetMapping("/history_lead_order")
    @Operation(summary = "带单人-历史带单")
    public R<IPage<HistoryOrderVO>> listHistoryOrders(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(leadOrdersService.listHistoryOrders(page, leadId)));
    }

    @GetMapping("/follow_user")
    @Operation(summary = "带单人-跟单用户")
    public R<IPage<FollowerVO>> listFollower(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(followerService.listFollower(page, leadId)));
    }

    @GetMapping("/managements")
    @Operation(summary = "带单人-带单管理")
    public R<IPage<LeadManagementVO>> listLeadManagement(Query query, Long clientId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listLeadManagement(page, clientId)));
    }

    @GetMapping("/lead_profit_sharing")
    @Operation(summary = "带单人-分润")
    public R<IPage<ProfitSharingVO>> listProfitSharing(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listProfitSharing(page, leadId)));
    }

    @GetMapping("/lead_profit_sharing_detail")
    @Operation(summary = "带单人-分润详情")
    public R<IPage<ProfitSharingDetailVO>> listProfitSharingDetail(Query query, Long leadId, LocalDate date) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listProfitSharingDetail(page, leadId, date)));
    }

    @Operation(summary = "获取带单人其他账户带单")
    @GetMapping("/list_leads")
    public R<List<LeadVO>> listLead(@Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity lead = leadService.getById(leadId);
		AssertUtils.assertTrue(lead != null, "带单人不存在");
        List<LeadEntity> leadEntities = leadService.list(new QueryWrapper<LeadEntity>()
			    .eq("client_id", lead.getClientId())
                .eq("open_flag", FlagEnum.TRUE.getValue())
			    .eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue())
			    .eq("enabled_flag", FlagEnum.FALSE.getValue()));
        List<LeadVO> leadVOS = new ArrayList<>();
        Set<Long> ids = leadEntities.stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());
        List<AccountGroupEntity> accountGroupEntities = ids.isEmpty() ? java.util.Collections.emptyList() : otherMapper.listAccountGroupByIds(ids);
        Map<Long, AccountGroupEntity> accountGroupEntityMap = accountGroupEntities.stream().collect(Collectors.toMap(AccountGroupEntity::getId, entity -> entity));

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

    @Operation(summary = "获取账户跟单状态，true代表已跟单 false=未跟单")
    @GetMapping("/account_follow_status")
    public R<Boolean> getLeadStatus(@Parameter(description = "交易账户Id", required = true) @NotNull @RequestParam Long tradeAccountId) {
        FollowerEntity followerEntity = followerService.getOne(new QueryWrapper<FollowerEntity>().eq("trade_account_id", tradeAccountId)
                .eq("status", "10"));
        if (followerEntity == null) {
            return R.data(Boolean.FALSE);
        } else {
            return R.data(Boolean.TRUE);
        }
    }

    @Operation(summary = "带单人信息")
    @GetMapping("/lead_info")
    public R<LeadInfoVO> getLead(@Parameter(description = "交易账户Id", required = true) @NotNull @RequestParam Long tradeAccountId) {
        LeadEntity leadEntity = leadService.getByTradeAccountId(tradeAccountId);
        LeadInfoVO vo = new LeadInfoVO();
        BeanUtils.copyProperties(leadEntity, vo);
        AccountGroupEntity accountGroupEntity = otherMapper.getAccountGroupById(leadEntity.getAccountGroupId());
        vo.setGroupCode(accountGroupEntity.getGroupCode());
        return R.data(vo);
    }


    @Operation(summary = "测试跟单")
    @GetMapping("/test")
    public void test(@Parameter(description = "交易账户Id", required = true) @NotNull @RequestParam Long id){
        applicationService.bagOrderHandler(otherMapper.getByOrderId(id));
    }

    @Operation(summary = "测试平仓单")
    @GetMapping("/test2")
    public void test2(@Parameter(description = "交易账户Id", required = true) @NotNull @RequestParam Long id){
        applicationService.outOrderHandler(otherMapper.getByOrderId(id));
    }

    @GetMapping("/key_metrics")
    @Operation(summary = "带单人-关键指标（夏普比率/恢复系数/收益波动率/最大回撤/分期收益率）")
    public R<LeadKeyMetricsVO> getKeyMetrics(
            @Parameter(description = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadRatingService.getKeyMetrics(leadId));
    }
}
