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
package org.trade.core.vo.page;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.BagOrderEntity;

/**
 * 持仓订单 视图实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BagOrderPageVO extends BagOrderEntity {
	private static final long serialVersionUID = 1L;

	/**
	 * 配置
	 */
//	@JsonIgnore
//	@Schema(description = "配置")
//	private String conf;

	/**
	 * 订阅Symbol
	 */
	@Schema(description = "订阅Symbol")
	private String subSymbol;
	/**
	 * 品种小数位
	 */
	@Schema(description = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 图标
	 */
	@Schema(description = "图标")
	private String imgUrl;
	/**
	 * 別名
	 */
	@Schema(description = "別名")
	private String alias;

	/**
	 * 交易账户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID")
	private Long accountId;
	/**
	 * 交易账户名
	 */
	@Schema(description = "交易账户名")
	private String accountName;
	/**
	 * 用户登录账户
	 */
	@Schema(description = "用户登录账户")
	private String userAccount;
	/**
	 * 用户名称
	 */
	@Schema(description = "用户名称")
	private String userName;

	/**
	 * 追加预付款比例
	 */
	@Schema(description = "追加预付款比例")
	private Integer addAdvanceCharge;
	/**
	 * 强制平仓比例【平仓】
	 */
	@Schema(description = "强制平仓比例")
	private Integer compelCloseRatio;
}
