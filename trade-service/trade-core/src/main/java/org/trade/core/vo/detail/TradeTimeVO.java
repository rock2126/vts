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
package org.trade.core.vo.detail;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;

/**
 * 交易时间(星期*) 视图实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class TradeTimeVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/** 星期一 */
	@JSONField(ordinal = 1, name = "MONDAY")
	private JSONObject monday;

	/** 星期二 */
	@JSONField(ordinal = 2, name = "TUESDAY")
	private JSONObject tuesday;

	/** 星期三 */
	@JSONField(ordinal = 3, name = "WEDNESDAY")
	private JSONObject wednesday;

	/** 星期四 */
	@JSONField(ordinal = 4, name = "THURSDAY")
	private JSONObject thursday;

	/** 星期五 */
	@JSONField(ordinal = 5, name = "FRIDAY")
	private JSONObject friday;

	/** 星期六 */
	@JSONField(ordinal = 6, name = "SATURDAY")
	private JSONObject saturday;

	/** 星期日 */
	@JSONField(ordinal = 7, name = "SUNDAY")
	private JSONObject sunday;

}
