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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.OrdersEntity;
import org.trade.core.vo.page.AccountPageVO;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单 视图实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrdersDetailVO extends OrdersEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 订阅Symbol
	 */
	@ApiModelProperty(value = "订阅Symbol")
	private String subSymbol;

	/**
	 * 用户信息
	 */
	@ApiModelProperty(value = "用户信息")
	private AccountPageVO accountDetail;

	/**
	 * 成交记录集合
	 */
	@ApiModelProperty(value = "成交记录集合")
	private List<TradeRecordsDetailVO> tradeRecordsInfo = new ArrayList<>();
}
