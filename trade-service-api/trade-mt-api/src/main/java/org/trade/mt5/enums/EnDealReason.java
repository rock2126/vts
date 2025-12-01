package org.trade.mt5.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 交易的原因列于 IMTDeal::EnDealReason
 */
@Getter
@AllArgsConstructor
public enum EnDealReason {
	DEAL_REASON_CLIENT(0), //该交易由客户通过客户端手动进行。
	DEAL_REASON_EXPERT(1), //该交易由客户使用策略交易系统进行。
	DEAL_REASON_DEALER(2), //该交易由交易员通过经理端进行。
	DEAL_REASON_SL(3), //该交易因止损激活而进行。
	DEAL_REASON_TP(4), //该交易因止盈激活而进行。
	DEAL_REASON_SO(5), //该交易在客户达到强制平仓水平时进行。
	DEAL_REASON_ROLLOVER(6), //该交易在为收取库存费重新开仓时进行。
	DEAL_REASON_EXTERNAL_CLIENT(7), //该交易从外部交易系统进行。与 DEAL_REASON_EXTERNAL_SERVICE 截然相反，手续费以该交易类型收取。
	DEAL_REASON_VMARGIN(8), //进行交易以收取变动预付款。
	DEAL_REASON_GATEWAY(9), //通过连接到平台的 MetaTrader 5 网关进行交易。
	DEAL_REASON_SIGNAL(10), //根据客户端中的订阅，该交易因复制 交易信号而进行。
	DEAL_REASON_SETTLEMENT(11), //因期货/期权交割日生效而强制平仓。
	DEAL_REASON_TRANSFER(12), //该交易因将具有计算价格的持仓移至具有相同基础资产的新交易品种而进行。
	DEAL_REASON_SYNC(13), //该交易在 将交易账户与外部系统同步时进行 。
	DEAL_REASON_EXTERNAL_SERVICE(14), //出于技术原因从外部交易系统执行的交易（例如，更正客户的交易状态）。该交易类型上不收取手续费。
	DEAL_REASON_MIGRATION(15), //该交易在从 MetaTrader 4 服务器导入客户的交易操作时创建。
	DEAL_REASON_MOBILE(16), //该交易通过 Android 或 iPhone 的 MetaTrader 5 移动端进行。
	DEAL_REASON_WEB(17), //该交易通过网页端进行。
	DEAL_REASON_SPLIT(18); //该交易因交易品种分割而进行。

	/** 编码 */
	@EnumValue
	private final Integer code;

	/** 根据值获取枚举项 */
	public static EnDealReason fromValue(int code) {
		for (EnDealReason enDealReason : EnDealReason.values()) {
			if (enDealReason.getCode() == code) {
				return enDealReason;
			}
		}
		System.err.println("No constant with value " + code);
		return null;
	}
}
