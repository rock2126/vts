package org.trade.agent.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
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
	@Scheduled(cron = "0/10 * * * * ? ")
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
