package org.springblade.plugin.license.constant;

import org.springblade.core.plugin.license.common.constant.UtilConstant;

/**
 * 应用常量
 */
public interface AppConstant {
	/**
	 * 应用名称
	 */
	String APPLICATION_LICENSE_NAME = UtilConstant.APPLICATION_LICENSE_NAME;

	/**
	 * lic控制字典KEY
	 */
	String LIC_DICT_KEY = "license_type";

	/**
	 * 基础授权 KEY 值
	 */
	String BUSINESS_BASE_INFO_KEY = "1";
	/**
	 * 基础授权 之 限制管理员操作 KEY
	 */
	String BUSINESS_BASE_INFO_LIMIT_ADMIN_PROP = "limitAdminOperate";
	/**
	 * 租户数量
	 */
	String BUSINESS_BASE_INFO_TENANT_NUM_PROP = "tenantNum";


	/**
	 * 交易授权 KEY 值
	 */
	String TRADE_AUTH_KEY = "2";
	/**
	 * 交易授权 之 交易额限制 KEY
	 */
	String TRADE_AUTH_TRADE_AMOUNT_LIMIT = "tradeAmountLimit";
	/**
	 * 交易授权 之 交易时间限制 KEY
	 */
	String TRADE_AUTH_TRADE_TIME_LIMIT = "tradeTimeLimit";


	/**
	 * lic缓存字典值
	 */
	String LICENSE_CACHE = "blade:license::";

	String LICENSE_CACHE_KEY_JSON_STR = "blade:license::authinfo:jsonstr";
}
