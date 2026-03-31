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
package org.trade.crm.vo.detail;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.enums.KycAuthEnum;
import org.trade.crm.enums.RegisterWay;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户 视图实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
public class ClientGroupDetailVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主健ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主健ID")
	private Long id;
	/**
	 * 账户组ID
	 */
	@Schema(description = "账户组ID")
	private String accountGroupId;
	/**
	 * 组名称
	 */
	@Schema(description = "组名称")
	private String groupName;
	/**
	 * 识别码
	 */
	@Schema(description = "识别码")
	private String code;
	/**
	 * KYC认证
	 */
	@Schema(description = "KYC认证")
	private KycAuthEnum kycAuth;
	/**
	 * 注册方式
	 */
	@Schema(description = "注册方式")
	private RegisterWay registerWay;
	/**
	 * 支付方式
	 */
	@Schema(description = "支付方式")
	private String payWay;
	/**
	 * 出金方式
	 */
	@Schema(description = "出金方式")
	private String withdrawalWay;
	/**
	 * 出金申请次数
	 */
	@Schema(description = "出金申请次数")
	private Integer withdrawalLimitCount;
	/**
	 * 出金金额（累计）
	 */
	@Schema(description = "出金金额（累计）")
	private BigDecimal withdrawalLimitMoney;
	/**
	 * 出金判断周期
	 */
	@Schema(description = "出金判断周期")
	private Integer withdrawalLimitCycle;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
}
