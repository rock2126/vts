/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.core.sharding.constant;

/**
 * ShardingSphere常量
 *
 * @author Chill
 */
public interface ShardingConstant {
	/**
	 * sharding数据源缓存名
	 */
	String SHARDING_DATASOURCE_KEY = "sharding";

	/**
	 * 租户动态数据源键
	 */
	String TENANT_DYNAMIC_DATASOURCE_PROP = "blade.tenant.dynamic-datasource";

}
