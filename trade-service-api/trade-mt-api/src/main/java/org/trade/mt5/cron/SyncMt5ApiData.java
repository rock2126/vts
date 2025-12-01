package org.trade.mt5.cron;

import lombok.extern.slf4j.Slf4j;
import org.trade.mt5.utils.Mt5ConnectorUtil;
import org.trade.mt5.utils.Mt5WebApiUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 同步MT5接口数据
 */
@Slf4j
@Component
public class SyncMt5ApiData {

	/**
	 * 同步数据
	 */
	@Scheduled(fixedRate = 30000)	// 间隔30秒执行一次
	public void syncData(){
//		log.info("------ 同步MT5数据开始 ------");
		// 连接认证
		Mt5ConnectorUtil mt5Connector = Mt5ConnectorUtil.connectionAuth();
		if (mt5Connector != null) {
			// 同步交易账户组
			Mt5WebApiUtil.getInstance().syncGroup(mt5Connector);
			// 同步交易品种
			Mt5WebApiUtil.getInstance().syncSymbol(mt5Connector);
			// 同步交易账户
			Mt5WebApiUtil.getInstance().syncTradeAccount(mt5Connector, "*");

			log.info("====== 同步MT5数据完成 ======");
		} else
			log.error("MT5 认证失败！");
	}

}
