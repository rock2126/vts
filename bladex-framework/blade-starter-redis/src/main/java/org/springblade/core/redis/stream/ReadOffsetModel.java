/*
 *      Copyright (c) 2018-2028, DreamLu All rights reserved.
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
 *  Author: DreamLu 卢春梦 (596392912@qq.com)
 */

package org.springblade.core.redis.stream;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.stream.ReadOffset;

/**
 * stream read offset model
 *
 * @author L.cm
 */
@Getter
@RequiredArgsConstructor
public enum ReadOffsetModel {

	/**
	 * 从开始的地方读
	 */
	START(ReadOffset.from("0-0")),
	/**
	 * 从最近的偏移量读取。
	 */
	LATEST(ReadOffset.latest()),
	/**
	 * 读取所有新到达的元素，这些元素的id大于最后一个消费组的id。
	 */
	LAST_CONSUMED(ReadOffset.lastConsumed());

	/**
	 * readOffset
	 */
	private final ReadOffset readOffset;

}
