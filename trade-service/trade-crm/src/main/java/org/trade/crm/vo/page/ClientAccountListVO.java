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
package org.trade.crm.vo.page;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.AccountEntity;
import org.trade.core.enums.AccountFundTransfer;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.UsableAdvanceCharge;
import org.trade.core.serialize.BigDecimalSerialize;

import java.math.BigDecimal;


/**
 * 客户交易账户 page
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "ClientAccountListVO对象", description = "客户交易账户")
public class ClientAccountListVO extends AccountEntity {
	private static final long serialVersionUID = 1L;

	// ---------------------- 账户组信息 ----------------------
	/**
	 * 组别
	 */
	@Schema(description = "组别")
	private String groupCode;
	/**
	 * 组名称
	 */
	@Schema(description = "组名称")
	private String groupName;
	/**
	 * 资金划转
	 */
	@Schema(description = "资金划转")
	private AccountFundTransfer fundTransfer;
	/**
	 * 订单模式【下单】
	 */
	@Schema(description = "订单模式")
	private OrderMode orderMode;
	/**
	 * 启用逐仓【下单、保证金】
	 */
	@Schema(description = "启用逐仓")
	private Boolean enableIsolated;
	/**
	 * 是否模拟
	 */
	@Schema(description = "是否模拟")
	private Boolean isSimulate;
	/**
	 * 启用链接【账户是否可以登录】
	 */
	@Schema(description = "启用链接")
	private Boolean enableConnect;
	/**
	 * 启用交易【下单】
	 */
	@Schema(description = "启用交易")
	private Boolean enableTrade;
	/**
	 * 可用预付款
	 */
	@Schema(description = "可用预付款")
	private UsableAdvanceCharge usableAdvanceCharge;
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
	/**
	 * 货币单位
	 */
	@Schema(description = "货币单位")
	private String currencyUnit;
	/**
	 * 货币小数位
	 */
	@Schema(description = "货币小数位")
	private Integer currencyDecimal;
	/**
	 * 简介
	 */
	@Schema(description = "简介")
	private String synopsis;

	// ---------------------- 统计 ----------------------
	/**
	 * 总盈亏
	 */
	@Schema(description = "总盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalProfitLoss = BigDecimal.ZERO;
}
