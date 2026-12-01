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
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "DepositOrder对象")
public class DepositOrderResultVO {

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "订单ID")
	private Long id;

	@Schema(description = "钱包地址")
	private String address;

	@Schema(description = "地址二维码")
	private String qrCode;

	@Schema(description = "创建时间")
	private Date createTime;

	@Schema(description = "银行卡账号")
	private String bankCard;

	@Schema(description = "姓名")
	private String userName;

	@Schema(description = "银行名称")
	private String bankName;

	@Schema(description = "支付到账金额")
	private BigDecimal receiptAmount;

	@Schema(description = "币种")
	private String symbol;

	@Schema(description = "取消订单时间")
	private Integer canncelOrderTime;

    private String orderNo;
    private BigDecimal requestedBaseAmount;
    private BigDecimal expectedPayAmount;
    private BigDecimal baseHandlingFee;
    private BigDecimal exchangeRate;


}
