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

package org.springblade.core.prometheus.pojo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * alert hook
 *
 * @author L.cm
 */
@Data
public class AlertMessage implements Serializable {

	/**
	 * 版本号
	 */
	private String version;
	/**
	 * 由于 “max_alerts” 而截断了多少警报
	 */
	private Integer truncatedAlerts;
	/**
	 * 分组 key
	 */
	private String groupKey;
	/**
	 * 状态 resolved|firing
	 */
	private String status;
	/**
	 * 接收者
	 */
	private String receiver;
	/**
	 * 分组 labels
	 */
	private Map<String, String> groupLabels;
	/**
	 * 通用 label
	 */
	private Map<String, String> commonLabels;
	/**
	 * 通用注解
	 */
	private Map<String, String> commonAnnotations;
	/**
	 * 扩展 url 地址
	 */
	private String externalURL;
	/**
	 * alerts
	 */
	private List<AlertInfo> alerts;

}
