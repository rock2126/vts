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
package org.springblade.core.jwt.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 单人模式平台枚举
 *
 * @author Chill
 */
@Getter
@AllArgsConstructor
public enum SingleLevel {

	/**
	 * 全平台仅可登录一人
	 */
	ALL("all", 1),

	/**
	 * 各应用仅可登录一人
	 */
	CLIENT("client", 2),
	;

	/**
	 * 名称
	 */
	final String name;
	/**
	 * 类型
	 */
	final int level;

	/**
	 * 匹配枚举值
	 *
	 * @param name 名称
	 * @return SingleLevel
	 */
	public static SingleLevel of(String name) {
		if (name == null) {
			return null;
		}
		SingleLevel[] values = SingleLevel.values();
		for (SingleLevel singleLevel : values) {
			if (singleLevel.name.equals(name)) {
				return singleLevel;
			}
		}
		return null;
	}

}
