package org.trade.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springblade.common.constant.AppNameConstant;
import org.springblade.core.cloud.client.BladeCloudApplication;
import org.springblade.core.launch.BladeApplication;
import org.springframework.context.annotation.ComponentScan;

@BladeCloudApplication
public class TradeAgentApplication {

	public static void main(String[] args) {
		BladeApplication.run(AppNameConstant.TRADE_AGENT, TradeAgentApplication.class, args);
	}
}
