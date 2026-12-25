package org.trade.operation.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Whitelisted sort fields for {@code TradingMapper.findUserTradingByPage}.
 * Maps incoming API sort field names (camelCase VO fields or SQL column aliases)
 * to canonical whitelist keys matched via static {@code <choose>} branches in XML.
 */
@Getter
@AllArgsConstructor
public enum UserTradingOrderByField {

	CLIENT_ID("client_id", "clientId", "td.client_id"),
	ACCOUNT("account", "account", "td.account"),
	CHANNEL_ID("channel_id", "channelId", "td.channel_id"),
	CREATE_TIME("create_time", "createTime", "td.create_time"),
	REAL_NAME("real_name", "realName", "td.real_name"),
	DEPOSIT("deposit", "deposit", "td.deposit"),
	WITHDRAWAL("withdrawal", "withdrawal", "td.withdrawal"),
	WITHDRAWAL_BACK("withdrawalBack", "withdrawal_back", "td.withdrawalBack"),
	NET_INCOME("netIncome", "net_income", "td.netIncome"),
	AVAILABLE_BALANCE("availableBalance", "available_balance", "td.availableBalance"),
	PROFIT("profit", "profit", "td.profit"),
	VOLUME("volume", "volume", "td.volume"),
	FAST_A_TIME("fastATime", "fast_a_time", "td.fastATime"),
	FAST_A_MONEY("fast_a_money", "fastAMoney", "COALESCE(fa.fast_a_money, 0)"),
	LAST_TRADE_TIME("last_trade_time", "lastTradeTime", "td.last_trade_time");

	private final String columnAlias;
	private final String alternateName;
	private final String sqlExpression;

	private static final Map<String, UserTradingOrderByField> LOOKUP;

	static {
		Map<String, UserTradingOrderByField> map = new HashMap<>();
		for (UserTradingOrderByField field : values()) {
			map.put(field.columnAlias, field);
			map.put(field.alternateName, field);
		}
		LOOKUP = Collections.unmodifiableMap(map);
	}

	/**
	 * Resolves a user-supplied sort field strictly against the whitelist.
	 *
	 * @param rawField incoming sort field name
	 * @return matching enum constant, or {@code null} if not allowed
	 */
	public static UserTradingOrderByField resolve(String rawField) {
		if (rawField == null) {
			return null;
		}
		String trimmed = rawField.trim();
		if (trimmed.isEmpty()) {
			return null;
		}
		return LOOKUP.get(trimmed);
	}
}
