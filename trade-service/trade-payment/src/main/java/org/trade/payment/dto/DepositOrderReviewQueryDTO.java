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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.enums.CertificateSatusEnum;
import org.trade.payment.enums.DOrdrderSatusEnum;
import org.trade.payment.enums.PaySatusEnum;

import java.util.Date;

/**
 * 入金订单表 实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@Schema(description = "DepositOrder对象", description = "入金订单表")
public class DepositOrderReviewQueryDTO {

	@Schema(description = "交易账户ID")
	private String tradeAccountId;

	@Schema(description = "客户账号")
	private String account;

	@Schema(description = "支付凭证状态")
	private CertificateSatusEnum certificateStatus;

	@Schema(description = "订单号")
	private String orderNo;

	@Schema(description = "渠道类型")
	private String channelNo;

	@Schema(description = "渠道类型值")
	private String channelNoValue;

	@Schema(description = "资源账号")
	private String resouceAccount;

	@Schema(description = "状态",hidden = true)
	private Integer status;

	@Schema(description = "创建开始时间")
	private String createStartTime;

	@Schema(description = "创建结束时间")
	private String createEndTime;

	@Schema(description = "到账开始时间")
	private String receiptStartTime;

	@Schema(description = "到账结束时间")
	private String receiptEndTime;





}
