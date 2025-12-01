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
package org.trade.payment.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.ApprovalEnum;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 出金审批
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "WithdrawalOrder对象", description = "出金订单审批")
public class WithdrawalOrderApprovalVO {

	@ApiModelProperty(value = "出金订单ID")
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "审批状态")
	@NotNull(message = "{param.not_null}")
	private ApprovalEnum approvalType;

	@ApiModelProperty(value = "拒绝原因")
	private String remark;

	@ApiModelProperty(value = "用户ID",hidden = true)
	@JsonSerialize(using = ToStringSerializer.class)
	private Long userId;

}
