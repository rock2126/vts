package org.trade.market.job;

import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.SpringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;
import org.trade.market.service.IDatasourceService;
import org.trade.market.service.IDsMarketService;

import java.util.List;

/**
 * 重新启动行情数据源定时任务
 */
@Slf4j
@Component
public class RestartDsJobHandler {

	@Autowired
	private IDatasourceService datasourceService;

	@Autowired
	@Qualifier("BinanceMarketServiceImpl")
	private IDsMarketService dsMarketService;

	/**
	 * 重新启动行情数据源
	 */
	@XxlJob("restartDatasource")
	public ReturnT<String> restartDatasource() throws Exception {
		String jobParam = XxlJobHelper.getJobParam();
		String[] split = jobParam.split(",");

		List<DatasourceEntity> dsList = datasourceService.list();
		for (String datasourceCode : split) {
			try {
				for (DatasourceEntity datasource : dsList) {
					if (datasourceCode.equals(datasource.getCode())) {
						if (datasource.getStatus() == UsableStatus.ENABLE) {
							String dsBean = null;
							if (datasource.getDsType() == MarketDsEnum.BINANCE) dsBean = "BinanceMarketServiceImpl";
							else if (datasource.getDsType() == MarketDsEnum.MT5) dsBean = "Mt5MarketServiceImpl";
							else if (datasource.getDsType() == MarketDsEnum.PRIMEXM) dsBean = "PrimexmMarketServiceImpl";
							else if (datasource.getDsType() == MarketDsEnum.ONEZERO) dsBean = "OnezeroMarketServiceImpl";

							if (dsBean != null) {
								IDsMarketService dsMarketService = SpringUtil.getBean(dsBean);
								// 重新连接
								dsMarketService.reConnect(datasourceCode);
								log.info("重新启动行情数据源：{}", datasourceCode);
							}
						} else break;
					}
				}
			} catch (Exception e) {
				log.error("重新启动行情数据源异常：{}", e.getMessage());
			}
		}

		return ReturnT.SUCCESS;
	}

}
