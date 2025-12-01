package org.trade.operation.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.springframework.stereotype.Component;
import org.trade.operation.service.ITradingService;

import javax.annotation.Resource;

@Component
public class OperationReportJobHandler {

	@Resource
	private ITradingService tradingService;

	@XxlJob("activeUserReportJob")
	public ReturnT<String> activeUserReportJob(String param) throws Exception {
		param = XxlJobHelper.getJobParam();
		tradingService.activeUserReportJob(param);
		return ReturnT.SUCCESS;
	}



}
