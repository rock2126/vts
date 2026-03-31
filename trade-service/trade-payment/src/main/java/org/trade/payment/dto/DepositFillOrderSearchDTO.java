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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.payment.enums.DFOrdrderSatusEnum;

/**
 * 入金补单表 视图实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
public class DepositFillOrderSearchDTO {
	private static final long serialVersionUID = 1L;
	/**
	 * 补单订单号
	 */
	@Schema(description = "补单订单号")
	private String fillOrderNo;


	@Schema(description = "客户订单号")
	private String userOrderNo;

	/**
	 * 客户账户
	 */
	@Schema(description = "客户账户")
	private String account;
	/**
	 * 交易账户ID
	 */
	@Schema(description = "交易账户ID")
	private Long tradeAccountId;


	@Schema(description = "补单状态")
	private DFOrdrderSatusEnum status;

	@Schema(description = "创建开始时间")
	private String createStartTime;

	@Schema(description = "创建结束时间")
	private String createEndTime;

	@Schema(description = "到账开始时间")
	private String receiptStartTime;

	@Schema(description = "到账结束时间")
	private String receiptEndTime;

}
