package org.trade.agent.job;

import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.stereotype.Component;
import org.trade.agent.service.ICommissionRecordsService;
import org.trade.agent.service.ILevelConfigService;
import org.trade.agent.service.IUsersService;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class RebateJobService {

	public static final String LOCK_PROCESS_ORDER = "lock:agent:job:process-order";
	public static final String LOCK_PROCESS_REBATE = "lock:agent:job:process-rebate";
	public static final String LOCK_INSTANT_SETTLEMENT = "lock:agent:job:instant-settlement";
	public static final String LOCK_LEVEL_PROMOTION_DEMOTION = "lock:agent:job:level-promotion-demotion";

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
	@RedisLock(value = LOCK_PROCESS_ORDER, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public void processOrderJob() {
		commissionRecordsService.processOrderJob();

	}

	/**
	 * 处理未结算数据
	 */
	@XxlJob("processRebateJob")
	@RedisLock(value = LOCK_PROCESS_REBATE, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public void processRebateJob(String param) {
		commissionRecordsService.processRebate();
	}


	/**
	 * 处理未结算数据
	 */
	@XxlJob("instantSettlementJob")
	@RedisLock(value = LOCK_INSTANT_SETTLEMENT, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public void instantSettlementJob() {
		commissionRecordsService.instantSettlement();
	}

	/**
	 * 代理商等级升降
	 */
	@XxlJob("levelPromotionDemotionJob")
	@RedisLock(value = LOCK_LEVEL_PROMOTION_DEMOTION, waitTime = 0, leaseTime = -1, type = LockType.REENTRANT)
	public void levelPromotionDemotionJob() {
		levelConfigService.levelPromotionDemotion();
	}


}
