package org.trade.market.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.trade.market.entity.QuoteSourceEntity;
import org.trade.market.enums.QuoteSourceType;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IQuoteSourceService;
import org.trade.market.service.IQuoteSourceMarketService;

import java.util.List;

/**
 * 重新启动行情源定时任务
 */
@Slf4j
@Component
public class RestartQuoteSourceJobHandler {

	@Autowired
	private IQuoteSourceService quoteSourceService;

	@Autowired
	@Qualifier("BinanceMarketServiceImpl")
	private IQuoteSourceMarketService quoteSourceMarketService;

	/**
	 * 重新启动行情源
	 */
	@XxlJob("restartQuoteSource")
	public ReturnT<String> restartQuoteSource() throws Exception {
		String jobParam = XxlJobHelper.getJobParam();
		String[] split = jobParam.split(",");

		List<QuoteSourceEntity> quoteSources = quoteSourceService.list();
		for (String quoteSourceCode : split) {
			try {
				for (QuoteSourceEntity quoteSource : quoteSources) {
					if (quoteSourceCode.equals(quoteSource.getCode())) {
						if (quoteSource.getStatus() == UsableStatus.ENABLE) {
							String quoteSourceBean = null;
							if (quoteSource.getQuoteSourceType() == QuoteSourceType.BINANCE) quoteSourceBean = "BinanceMarketServiceImpl";
							else if (quoteSource.getQuoteSourceType() == QuoteSourceType.MT5) quoteSourceBean = "Mt5MarketServiceImpl";
							else if (quoteSource.getQuoteSourceType() == QuoteSourceType.PRIMEXM) quoteSourceBean = "PrimexmMarketServiceImpl";
							else if (quoteSource.getQuoteSourceType() == QuoteSourceType.ONEZERO) quoteSourceBean = "OnezeroMarketServiceImpl";

							if (quoteSourceBean != null) {
								IQuoteSourceMarketService quoteSourceMarketService = SpringUtil.getBean(quoteSourceBean);
								// 重新连接
								quoteSourceMarketService.reConnect(quoteSourceCode);
								log.info("重新启动行情源：{}", quoteSourceCode);
							}
						} else break;
					}
				}
			} catch (Exception e) {
				log.error("重新启动行情源异常：{}", e.getMessage());
			}
		}

		return ReturnT.SUCCESS;
	}

}
