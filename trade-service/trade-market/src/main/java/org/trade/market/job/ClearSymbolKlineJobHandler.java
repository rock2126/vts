package org.trade.market.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 清理K线定时任务
 */
@Slf4j
@Component
public class ClearSymbolKlineJobHandler {

	/**
	 * 定时清理K线
	 */
	@XxlJob("clearSymbolKline")
	public ReturnT<String> clearSymbolKline() throws Exception {
		String jobParam = XxlJobHelper.getJobParam();

		return ReturnT.SUCCESS;
	}

}
