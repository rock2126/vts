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
package org.trade.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;
import java.util.Date;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.crm.enums.KycAuthEnum;
import org.trade.crm.enums.RegisterWay;

/**
 * 客户用户组 实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
@TableName("crm_client_group")
@ApiModel(value = "ClientGroup对象", description = "客户用户组")
@EqualsAndHashCode(callSuper = true)
public class ClientGroupEntity extends TenantEntity {

	/**
	 * 组名称
	 */
	@ApiModelProperty(value = "组名称")
	private String groupName;
	/**
	 * 识别码
	 */
	@ApiModelProperty(value = "识别码")
	private String code;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "账户组ID")
	private String accountGroupId;
	/**
	 * 是否KYC认证
	 */
	@ApiModelProperty(value = "是否KYC认证")
	private KycAuthEnum kycAuth;
	/**
	 * 注册方式
	 */
	@ApiModelProperty(value = "注册方式")
	private RegisterWay registerWay;
	/**
	 * 支付方式
	 */
	@ApiModelProperty(value = "支付方式")
	private String payWay;
	/**
	 * 出金方式
	 */
	@ApiModelProperty(value = "出金方式")
	private String withdrawalWay;
	/**
	 * 出金申请次数
	 */
	@ApiModelProperty(value = "出金申请次数")
	private Integer withdrawalLimitCount;
	/**
	 * 出金金额（累计）
	 */
	@ApiModelProperty(value = "出金金额（累计）")
	private BigDecimal withdrawalLimitMoney;
	/**
	 * 出金判断周期
	 */
	@ApiModelProperty(value = "出金判断周期")
	private Integer withdrawalLimitCycle;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

}
