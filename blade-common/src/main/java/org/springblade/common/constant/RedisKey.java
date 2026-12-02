package org.springblade.common.constant;

/**
 * redis Key
 */
public interface RedisKey {

	// 行情
	String MARKET_QUOTE_SOURCE_CONF = "market:quote-source:conf";				// 行情源配置信息
	String MARKET_QUOTE_SOURCE_SUBSCRIBE = "market:quote-source:subscribe";		// 行情源订阅信息
	String MARKET_SYMBOL_CONF = "market:symbol:conf";				// 行情源品种配置信息
	String MARKET_NEW_TICKER = "market:new-ticker";					// 交易对的最新Tickers
	String MARKET_LATEST_PRICE = "market:latest:price";				// 最新行情报价
	String MARKET_LATEST_DEPTH = "market:latest:depth";				// 最新行情深度
	String MARKET_SPREAD_PRICE = "market:spread:price";				// 点差价格
	String MARKET_SPREAD_DEPTH = "market:spread:depth";				// 点差深度
	String MARKET_PRICE_1MIN = "market:price:1min";					// 存储1分钟价格

	// 延迟用户
	String TRADE_DELAY_USER = "trade:delay:user";					// 延迟用户信息
	// 交易品种假期
	String TRADE_SYMBOL_HOLIDAY = "trade:symbol:holiday";

	// 跟单
	String FOLLOW_ACCOUNT_INFO = "follow:account:info";				// 跟单账户信息

	// 订单
	String ORDER_LIMIT = "trade:order:limit";						// 限价单
	String ORDER_STOP_LOSS = "trade:order:stop-loss";				// 止损单
	String ORDER_TAKE_PROFIT = "trade:order:take-profit";			// 止盈单
	String ORDER_MARKET_STOP_LOSS = "trade:order:market-stop-loss";	// 止损市价单
	String ORDER_LIMIT_STOP_LOSS = "trade:order:limit-stop-loss";	// 止损限价单
	String ORDER_LIMIT_STOP_LOSS_TRIGGER = "trade:order:limit-stop-loss-trigger";	// 止损限价单【触发】

	// 持仓
	String BAG_ORDER_ORDERS = "trade:bag-order:orders";				// 全部持仓单
	String BAG_ORDER_CROSS = "trade:bag-order:cross";				// 全仓账户持仓单盈亏
	String BAG_ORDER_ISOLATED = "trade:bag-order:isolated";			// 逐仓账户持仓单盈亏
	// 保证金
	String MARGIN_CROSS_HIGH_SORT = "trade:margin:cross-high-sort";			// 全仓账户保证金比例排序【高风险】
	String MARGIN_ISOLATED_HIGH_SORT = "trade:margin:isolated-high-sort";	// 逐仓账户保证金比例排序【高风险】

	// 账号
	String ACCOUNT_INFO = "cache:account:info";						// 账号信息

	// 账号组
	String ACCOUNT_GROUP_INFO = "cache:account-group:info";			// 账号组信息
	String TRADE_GROUP_SYMBOL_CONF = "trade:group-symbol:conf";		// 账户组品种配置信息

	// 交易品种
	String SYMBOL_INFO = "cache:symbol:info";				// 交易品种信息
	String SYMBOL_CONF = "cache:symbol:conf";				// 交易品种配置
	String AGS_CONF = "cache:ags:conf";						// 账号组交易品种配置

	// 验证码
	String VALIDATE_CODE_EMAIL = "validate:code:email";		// 邮箱验证码
	String VALIDATE_CODE_PHONE = "validate:code:phone";		// 手机验证码

}
