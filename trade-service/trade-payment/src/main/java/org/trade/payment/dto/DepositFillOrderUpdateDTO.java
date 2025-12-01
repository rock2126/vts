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
package org.trade.payment.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 入金补单表 实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
@ApiModel(value = "DepositFillOrder对象", description = "入金补单表")
public class DepositFillOrderUpdateDTO {

	@ApiModelProperty(value = "ID")
	@NotNull(message = "{param.not_null}")
	private Long id;
	/**
	 * 用户订单号
	 */
	@ApiModelProperty(value = "客户入金订单号")
	@NotBlank(message = "{param.not_null}")
	private String userOrderNo;


	@ApiModelProperty(value = "入金交易账号")
	@NotBlank(message = "{param.not_null}")
	private String tradingAccountId;

	/**
	 * 实际转入金额
	 */
	@ApiModelProperty(value = "实际转入金额")
	@NotNull(message = "{param.not_null}")
	private BigDecimal actualAmount;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "补单备注")
	private String remark;


	@ApiModelProperty(value = "凭证图片，多张用逗号隔开")
	@NotNull(message = "{param.not_null}")
	private String voucherPicture;



}
