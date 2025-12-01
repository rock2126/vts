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

import java.math.BigDecimal;
import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "DepositOrder对象", description = "入金订单表")
public class DepositOrderResultVO {

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "订单ID")
	private Long id;

	@ApiModelProperty(value = "钱包地址")
	private String address;

	@ApiModelProperty(value = "地址二维码")
	private String qrCode;

	@ApiModelProperty(value = "创建时间")
	private Date createTime;

	@ApiModelProperty(value = "银行卡账号")
	private String bankCard;

	@ApiModelProperty(value = "姓名")
	private String userName;

	@ApiModelProperty(value = "银行名称")
	private String bankName;

	@ApiModelProperty(value = "支付到账金额")
	private BigDecimal receiptAmount;

	@ApiModelProperty(value = "币种")
	private String symbol;

	@ApiModelProperty(value = "取消订单时间")
	private Integer canncelOrderTime;


}
