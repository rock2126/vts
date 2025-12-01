package org.trade.follow.task;

import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.trade.follow.service.IApplicationService;

import javax.annotation.Resource;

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
