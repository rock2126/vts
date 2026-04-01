package org.trade.social.task;

import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.trade.social.service.IApplicationService;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class EarningRateJobHandler {


	@Resource
	private IApplicationService applicationService;


	@XxlJob("earningRateJobHandler")
	public void earningRateJobHandler() {
		applicationService.earningRateTask();
	}
}
