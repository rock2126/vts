package org.trade.market.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 清理价格定时任务
 */
@Slf4j
@Component
public class ClearSymbolPriceJobHandler {

	/**
	 * 定时清理价格
	 */
	@XxlJob("clearSymbolPrice")
	public ReturnT<String> clearSymbolPrice(String param) throws Exception {
		System.out.println("定时清理价格");
		return ReturnT.SUCCESS;
	}

}
