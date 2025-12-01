package org.springblade.common.constant;

/**
 * Redis 锁 key
 */
public interface RedisLockConstant {

	/** 交易核心 - 订单锁 */
	String LOCK_CORE_ORDER = "lock:core:order";

	/** 交易核心 - 交易账户锁 */
	String LOCK_CORE_TRADE_ACCOUNT = "lock:core:trade-account";
	/** 支付平台 - 账户锁 */
	String LOCK_CORE_ACCOUNT = "lock:core:account";

	String LOCK_CORE_FUND_CHANGE = "lock:core:fund:change";

	String LOCK_CRM_SEND_PHONE = "lock:crm:send:phone";

	String LOCK_CRM_SEND_EMAIL = "lock:crm:send:email";

	/** CRM业务 - 用户锁 */
	String LOCK_CRM_USER = "lock:crm:user";

	/**
	 * 手机注册
	 */
    String LOCK_CRM_PHONE ="lock:crm:phone" ;

	String GOOGLE_BIND_CREATE = "google:bind:create";
}
