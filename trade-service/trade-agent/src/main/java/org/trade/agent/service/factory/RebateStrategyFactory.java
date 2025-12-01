package org.trade.agent.service.factory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.trade.agent.enums.RebateTypeEnum;
import org.trade.agent.enums.StrategyEnum;
import org.trade.agent.service.strategy.RebateStrategy;

import java.util.HashMap;
import java.util.Map;

@Component
public class RebateStrategyFactory {
	@Autowired
	private Map<String, RebateStrategy> strategyMap;

	public RebateStrategy getStrategy(RebateTypeEnum rebateType) {
		switch (rebateType) {
			case FIXED_AMOUNT:
				return strategyMap.get(StrategyEnum.FIXEDAMOUNT.getBeanName());
			case NET_DEPOSIT_PERCENTAGE:
				return strategyMap.get(StrategyEnum.NETDEPOSIT.getBeanName());
			case FEE_PERCENTAGE:
				return strategyMap.get(StrategyEnum.FEEPERCENT.getBeanName());
			case PROFIT_LOSS_PERCENTAGE:
				return strategyMap.get(StrategyEnum.PROFITLOSS.getBeanName());
			default:
				throw new IllegalArgumentException("无效返佣类型");
		}
	}
}
