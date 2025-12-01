package org.trade.agent.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.stereotype.Component;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.service.ILevelConfigService;
import org.trade.agent.service.IUsersService;

import javax.annotation.Resource;

@Slf4j
@Component
public class RebateJobService {


	@Resource
	private ICommissionRecordsService commissionRecordsService;

	@Resource
	private IUsersService usersService;

	@Resource
	private ILevelConfigService levelConfigService;


	/**
	 * 处理订单生成未结算
	 */
	@XxlJob("processOrderJob")
	public void processOrderJob() {
		commissionRecordsService.processOrderJob();

	}

	/**
	 * 处理未结算数据
	 */
	@XxlJob("processRebateJob")
	public void processRebateJob(String param) {
		commissionRecordsService.processRebate();
	}


	/**
	 * 处理未结算数据
	 */
	@XxlJob("instantSettlementJob")
	public void instantSettlementJob() {
		commissionRecordsService.instantSettlement();
	}

	/**
	 * 代理商等级升降
	 */
	@XxlJob("levelPromotionDemotionJob")
	public void levelPromotionDemotionJob() {
		levelConfigService.levelPromotionDemotion();
	}


}
