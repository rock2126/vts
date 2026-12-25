package org.trade.agent.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 本地定时任务兜底入口（默认关闭，生产由 XXL-JOB 统一调度，避免与 @XxlJob 双重触发）
 */
@Component
@Slf4j
@ConditionalOnProperty(prefix = "agent.job.local-schedule", name = "enabled", havingValue = "true", matchIfMissing = false)
public class RebateJob {

	@Resource
	private RebateJobService rebateJobService;

	/**
	 * 生成未结算数据
	 */
	@Scheduled(cron = "0/5 * * * * ? ")
	public void processOrderJob() {
		rebateJobService.processOrderJob();
	}

	/**
	 * 凌晨执行，用于天月周季度结算
	 */
	@Scheduled(cron = "0 0 0 * * ? ")
	public void processRebateJob() {
		log.info("开始运行佣金结算定时器");
		rebateJobService.processRebateJob("false");
	}

	/**
	 * 实时结算
	 */
	@Scheduled(cron = "0/10 * * * * ? ")
	public void instantSettlementJob() {
		rebateJobService.instantSettlementJob();
	}

}
