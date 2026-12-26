package org.trade.agent.client;

import com.alibaba.nacos.plugin.auth.constant.Constants;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.service.IUserStatisticsService;
import org.trade.agent.service.IUsersService;
import org.trade.agent.vo.AgentCommissionRecordsVO;
import org.trade.agent.vo.CommissionDataVO;
import org.trade.agent.vo.InvitesVO;
import org.trade.agent.vo.UserStatisticsVO;
import springfox.documentation.annotations.ApiIgnore;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@RestController
@AllArgsConstructor
@RequestMapping("agent/count")
@Tag(name = "代理商后台首页统计")
public class UserStatisticsController extends BladeController {

	private final IUserStatisticsService userStatisticsService;


	@GetMapping("/countData")
	@Operation(summary = "合作伙伴等级/新增佣金折线图统计/钱包余额统计", description = "")
	public R<UserStatisticsVO> countData() {
		UserStatisticsVO userStatisticsVO = userStatisticsService.countData();
		return R.data(userStatisticsVO);
	}

	@GetMapping("/invitesCount")
	@Operation(summary = "邀请折线图统计", description = "")
	public R<List<InvitesVO>> invitesCount(InvitesCountDTO invitesCountDTO) {
		List<InvitesVO> invitesVOS = userStatisticsService.invitesCount(invitesCountDTO);
		return R.data(invitesVOS);
	}

	@GetMapping("/commissionCount")
	@Operation(summary = "佣金折线图统计", description = "")
	public R<List<CommissionDataVO>> commissionCount(InvitesCountDTO invitesCountDTO) {
		if (invitesCountDTO == null || invitesCountDTO.getCountTimeType() == null) {
			throw new IllegalArgumentException("countTimeType is required");
		}
		List<CommissionDataVO> commissionDataVOList = userStatisticsService.commissionLineCount(invitesCountDTO);
		if (!CollectionUtils.isEmpty(commissionDataVOList)) {
			commissionDataVOList.forEach(commissionDataVO -> {
				commissionDataVO.setAmount(null != commissionDataVO.getAmount() ? commissionDataVO.getAmount().setScale(2, RoundingMode.HALF_DOWN) : BigDecimal.ZERO);
			});
		}
		return R.data(commissionDataVOList);
	}


	@GetMapping("/agentCommissionDetailsPage")
	@Operation(summary = "返佣明细", description = "")
	public R<IPage<AgentCommissionRecordsVO>> agentCommissionDetailsPage(Query query) {
		IPage<AgentCommissionRecordsVO> pages = userStatisticsService.commissionDetailsListPage(Condition.getPage(query));
		return R.data(pages);
	}


}
