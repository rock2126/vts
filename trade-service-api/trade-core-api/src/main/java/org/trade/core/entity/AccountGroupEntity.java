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
package org.trade.core.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.AccountFundTransfer;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.UsableAdvanceCharge;
import org.trade.core.enums.UsableStatus;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 交易账户组 实体类
 *
 * @author trade
 * @since 2024-04-25
 */
@Data
@TableName("trade_account_group")
@ApiModel(value = "AccountGroup对象", description = "交易账户组")
public class AccountGroupEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 组别
	 */
	@ApiModelProperty(value = "组别")
	private String groupCode;
	/**
	 * 组名称
	 */
	@ApiModelProperty(value = "组名称")
	private String groupName;
	/**
	 * 货币单位
	 */
	@ApiModelProperty(value = "货币单位")
	private String currencyUnit;
	/**
	 * 货币小数位
	 */
	@ApiModelProperty(value = "货币小数位")
	private Integer currencyDecimal;
	/**
	 * 资金划转
	 */
	@ApiModelProperty(value = "资金划转")
	private AccountFundTransfer fundTransfer;
	/**
	 * 订单模式【下单】
	 */
	@ApiModelProperty(value = "订单模式")
	private OrderMode orderMode;
	/**
	 * 默认入金
	 */
	@ApiModelProperty(value = "默认入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal defaultDeposit;
	/**
	 * 可用历史
	 */
	@ApiModelProperty(value = "可用历史")
	private Integer usableHistory;
	/**
	 * 可用预付款
	 */
	@ApiModelProperty(value = "可用预付款")
	private UsableAdvanceCharge usableAdvanceCharge;
	/**
	 * 追加预付款比例
	 */
	@ApiModelProperty(value = "追加预付款比例")
	private Integer addAdvanceCharge;
	/**
	 * 强制平仓比例【平仓】
	 */
	@ApiModelProperty(value = "强制平仓比例")
	private Integer compelCloseRatio;
	/**
	 * 启用链接【账户是否可以登录】
	 */
	@ApiModelProperty(value = "启用链接")
	private Boolean enableConnect;
	/**
	 * 启用交易【下单】
	 */
	@ApiModelProperty(value = "启用交易")
	private Boolean enableTrade;
	/**
	 * 启用逐仓【下单、保证金】
	 */
	@ApiModelProperty(value = "启用逐仓")
	private Boolean enableIsolated;
	/**
	 * 强平后补偿后结余【平仓】
	 */
	@ApiModelProperty(value = "强平后补偿后结余")
	private Boolean enableQphbcfjy;
	/**
	 * 是否模拟
	 */
	@ApiModelProperty(value = "是否模拟")
	private Boolean isSimulate;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private UsableStatus status;
	/**
	 * 简介
	 */
	@ApiModelProperty(value = "简介")
	private String synopsis;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 是否删除
	 */
	@ApiModelProperty(value = "是否删除", hidden = true)
	private Boolean isDeleted;

}
