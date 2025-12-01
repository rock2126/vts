package org.trade.follow.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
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
import org.trade.follow.entity.FollowerEntity;
import org.trade.follow.entity.LeadEntity;
import org.trade.follow.mapper.OtherMapper;
import org.trade.follow.service.*;
import org.trade.follow.util.AssertUtils;
import org.trade.follow.vo.admin.LeadVO;
import org.trade.follow.vo.detail.*;
import org.trade.follow.vo.save.LeadSaveVO;
import org.trade.follow.vo.save.LeadSettingVO;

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
@RequestMapping("followApi/lead")
@Api(value = "跟单系统模块", tags = "带单人API接口")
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

    @PostMapping("/save")
    @ApiOperation(value = "带单人-新增")
    public R save(@Valid @RequestBody LeadSaveVO vo) {
        return R.status(leadService.create(vo));

    }

    @PostMapping("/settings")
    @ApiOperation(value = "带单人-设置")
    public R editSettings(@Valid @RequestBody LeadSettingVO vo) {
        return R.status(leadService.setting(vo));
    }

    @GetMapping("/detail")
    @ApiOperation(value = "带单人-详情")
    public R<LeadDetailVO> getDetail(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(applicationService.leadDetail(leadId));
    }

    @ApiOperation(value = "带单人-结束带单")
    @PostMapping("/close")
    public R close(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.status(leadService.close(leadId));
    }


    @GetMapping("/in_progress_bag")
    @ApiOperation(value = "带单人-查询是否有持仓订单")
    public R<Boolean> getLeadBagOrder(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.getLeadBagOrder(leadId));
    }

    @ApiOperation(value = "带单人-自动平仓")
    @GetMapping("/auto_close_position")
    public R<Boolean> autoClosePosition(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        return R.data(leadService.autoClosePosition(leadId));
    }

    @GetMapping("/statistics")
    @ApiOperation(value = "带单人-带单表现")
    public R<LeadStatisticsVO> getLeadStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId,
                                                 @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                 @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadStatistics(leadId, startDatetime, endDatetime));
    }

    @GetMapping("/profit_statistics")
    @ApiOperation(value = "带单人-累计盈亏")
    public R<LeadProfitStatisticsVO> getProfitStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId,
                                                         @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                         @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadProfitStatistics(leadId, startDatetime, endDatetime));
    }

    @GetMapping("/symbol_statistics")
    @ApiOperation(value = "带单人-交易偏好")
    public R<List<SymbolStatisticsVO>> getSymbolStatistics(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long id,
                                                           @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDateTime startDatetime,
                                                           @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDateTime endDatetime) {
        return R.data(applicationService.getLeadSymbolStatistics(id, startDatetime, endDatetime));
    }

    @GetMapping("/lead_plaza")
    @ApiOperation(value = "带单人-跟单广场")
    public R<IPage<LeadPlazaVO>> getLeadPlaza(Query query, @ApiParam(value = "当前交易账户", required = true) @NotNull @RequestParam Long tradeAccountId,
                                              @ApiParam(value = "开始时间", required = true) @NotNull @RequestParam LocalDate startDate,
                                              @ApiParam(value = "结束时间", required = true) @NotNull @RequestParam LocalDate endDate, String groupName) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.getLeadPlaza(page, tradeAccountId, startDate, endDate, groupName)));
    }


    @GetMapping("/current_lead_order")
    @ApiOperation(value = "带单人-当前带单")
    public R<IPage<LeadBagOrderVO>> listBagOrders(Query query, Long leadId) {
        return R.data(leadOrdersService.listBagOrders(Condition.getPage(query), leadId));
    }

    @GetMapping("/history_lead_order")
    @ApiOperation(value = "带单人-历史带单")
    public R<IPage<HistoryOrderVO>> listHistoryOrders(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(leadOrdersService.listHistoryOrders(page, leadId)));
    }

    @GetMapping("/follow_user")
    @ApiOperation(value = "带单人-跟单用户")
    public R<IPage<FollowerVO>> listFollower(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(followerService.listFollower(page, leadId)));
    }

    @GetMapping("/lead_managements")
    @ApiOperation(value = "带单人-带单管理")
    public R<IPage<LeadManagementVO>> listLeadManagement(Query query, Long clientId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listLeadManagement(page, clientId)));
    }

    @GetMapping("/lead_profit_sharing")
    @ApiOperation(value = "带单人-分润")
    public R<IPage<ProfitSharingVO>> listProfitSharing(Query query, Long leadId) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listProfitSharing(page, leadId)));
    }

    @GetMapping("/lead_profit_sharing_detail")
    @ApiOperation(value = "带单人-分润详情")
    public R<IPage<ProfitSharingDetailVO>> listProfitSharingDetail(Query query, Long leadId, LocalDate date) {
        IPage page = Condition.getPage(query);
        return R.data(page.setRecords(applicationService.listProfitSharingDetail(page, leadId, date)));
    }

    @ApiOperation(value = "获取带单人其他账户带单")
    @GetMapping("/list_leads")
    public R<List<LeadVO>> listLead(@ApiParam(value = "带单人Id", required = true) @NotNull @RequestParam Long leadId) {
        LeadEntity lead = leadService.getById(leadId);
		AssertUtils.assertTrue(lead != null, "带单人不存在");
        List<LeadEntity> leadEntities = leadService.list(new QueryWrapper<LeadEntity>()
			    .eq("client_id", lead.getClientId())
                .eq("open_flag", FlagEnum.TRUE.getValue())
			    .eq("audit_status", LeadAuditStatusEnum.APPROVED.getValue())
			    .eq("enabled_flag", FlagEnum.FALSE.getValue()));
        List<LeadVO> leadVOS = new ArrayList<>();
        Set<Long> ids = leadEntities.stream().map(LeadEntity::getAccountGroupId).collect(Collectors.toSet());
        List<AccountGroupEntity> accountGroupEntities = otherMapper.listAccountGroupByIds(ids);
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

    @ApiOperation(value = "获取账户跟单状态，true代表已跟单 false=未跟单")
    @GetMapping("/account_follow_status")
    public R<Boolean> getLeadStatus(@ApiParam(value = "交易账户Id", required = true) @NotNull @RequestParam Long tradeAccountId) {
        FollowerEntity followerEntity = followerService.getOne(new QueryWrapper<FollowerEntity>().eq("trade_account_id", tradeAccountId)
                .eq("status", "10"));
        if (followerEntity == null) {
            return R.data(Boolean.FALSE);
        } else {
            return R.data(Boolean.TRUE);
        }
    }

    @ApiOperation(value = "带单人信息")
    @GetMapping("/lead_info")
    public R<LeadInfoVO> getLead(@ApiParam(value = "交易账户Id", required = true) @NotNull @RequestParam Long tradeAccountId) {
        LeadEntity leadEntity = leadService.getByTradeAccountId(tradeAccountId);
        LeadInfoVO vo = new LeadInfoVO();
        BeanUtils.copyProperties(leadEntity, vo);
        AccountGroupEntity accountGroupEntity = otherMapper.getAccountGroupById(leadEntity.getAccountGroupId());
        vo.setGroupCode(accountGroupEntity.getGroupCode());
        return R.data(vo);
    }


    @ApiOperation(value = "测试跟单")
    @GetMapping("/test")
    public void test(@ApiParam(value = "交易账户Id", required = true) @NotNull @RequestParam Long id){
        applicationService.bagOrderHandler(otherMapper.getByOrderId(id));
    }

    @ApiOperation(value = "测试平仓单")
    @GetMapping("/test2")
    public void test2(@ApiParam(value = "交易账户Id", required = true) @NotNull @RequestParam Long id){
        applicationService.outOrderHandler(otherMapper.getByOrderId(id));
    }
}
