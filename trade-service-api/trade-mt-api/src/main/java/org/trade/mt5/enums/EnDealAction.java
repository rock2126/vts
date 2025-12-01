package org.trade.mt5.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 由交易执行的操作类型以 IMTDeal::EnDealAction 枚举。
 */
@Getter
@AllArgsConstructor
public enum EnDealAction {
	DEAL_BUY(0), //买入交易。
	DEAL_SELL(1), //卖出交易。
	DEAL_BALANCE(2), //结余操作。
	DEAL_CREDIT(3), //信贷操作。
	DEAL_CHARGE(4), //其他费用/出金。
	DEAL_CORRECTION(5), //更正操作。
	DEAL_BONUS(6), //红利。该类型的操作影响客户的信贷资产 (IMTUser::Credit）。
	DEAL_COMMISSION(7), //手续费。
	DEAL_COMMISSION_DAILY(8), //每日手续费。
	DEAL_COMMISSION_MONTHLY(9), //每月手续费。
	DEAL_AGENT_DAILY(10), //每日代理手续费。
	DEAL_AGENT_MONTHLY(11), //每日代理手续费。
	DEAL_INTERESTRATE(12), //年利息累计。
	DEAL_BUY_CANCELED(13), //已取消的买入交易。使用 IMTExecution::TE_DEAL_CANCEL 交易执行，Gateway API 可以通知平台关于外部交易系统中以前执行的交易的取消。在这种情况下，之前执行的买入交易的类型被替换为该类型。清除交易的盈/损。然后重新计算客户的持仓，并添加/减去适当盈/损作为单独的结余操作。交易取消不会更改客户的订单历史。交易取消不会引起客户订单历史中的更改。DEAL_BUY_CANCELED 类型的交易不被纳入账户财务状况的计算，并在重新计算的持仓中不被考虑。
	DEAL_SELL_CANCELED(14), //已取消的卖出交易。使用 IMTExecution::TE_DEAL_CANCEL 交易执行，Gateway API 可以通知平台关于外部交易系统中以前执行的交易的取消。在这种情况下，之前执行的买入交易的类型被替换为该类型。清除交易的盈/损。然后重新计算客户的持仓，并添加/减去适当盈/损作为单独的结余操作。交易取消不会更改客户的订单历史。交易取消不会引起客户订单历史中的更改。DEAL_SELL_CANCELED 类型的交易不被纳入账户财务状况的计算，并在重新计算的持仓中不被考虑。
	DEAL_DIVIDEND(15), //股息操作。
	DEAL_DIVIDEND_FRANKED(16), //免税（非应税）股息操作（由公司而非客户纳税）。
	DEAL_TAX(17), //收税。
	DEAL_AGENT(18), //收取代理手续费。对代理收取即时手续费期间使用（每次代理的客户执行交易）。
	DEAL_SO_COMPENSATION(19), //与强制平仓事件 (IMTConGroup::TRADEFLAGS_SO_COMPENSATION) 后的负资产账户补偿相关的操作。
	DEAL_SO_COMPENSATION_CREDIT(20); //Withdrawing credit funds after a negative balance compensation operation (IMTConGroup::TRADEFLAGS_SO_COMPENSATION_CREDIT).

	/** 编码 */
	@EnumValue
	private final Integer code;

	/** 根据值获取枚举项 */
	public static EnDealAction fromValue(int code) {
		for (EnDealAction enDealAction : EnDealAction.values()) {
			if (enDealAction.getCode() == code) {
				return enDealAction;
			}
		}
		System.err.println("No constant with value " + code);
		return null;
	}
}
