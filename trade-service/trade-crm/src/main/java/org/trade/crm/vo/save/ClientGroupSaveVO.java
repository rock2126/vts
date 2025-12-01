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
package org.trade.crm.vo.save;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;
import org.trade.crm.enums.KycAuthEnum;
import org.trade.crm.enums.RegisterWay;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户用户组 实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
public class ClientGroupSaveVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主健ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主健ID")
	private Long id;
	/**
	 * 账户组ID
	 */
	@ApiModelProperty(value = "账户组ID", required = true)
	private String accountGroupId;
	/**
	 * 组名称
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "组名称", required = true)
	private String groupName;
	/**
	 * 识别码
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "识别码", required = true)
	private String code;
	/**
	 * KYC认证
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "KYC认证", required = true)
	private KycAuthEnum kycAuth;
	/**
	 * 注册方式
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "注册方式", required = true)
	private RegisterWay registerWay;
	/**
	 * 支付方式
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "支付方式", required = true)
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
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

}
