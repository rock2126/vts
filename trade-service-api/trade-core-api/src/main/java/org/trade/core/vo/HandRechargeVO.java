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
package org.trade.core.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.MoneyRecordsType;
import org.trade.core.serialize.BigDecimalSerialize;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 手动充值
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
public class HandRechargeVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 交易账户ID
	 */
	@NotNull(message = "{param.not_null}")
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "交易账户ID", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long accountId;
	/**
	 * 类型
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED)
	private MoneyRecordsType type;
	/**
	 * 金额
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;

	/**
	 * 外部幂等单号（如代理佣金提现工单号）
	 */
	@Schema(description = "外部幂等单号")
	private String orderNo;

}
