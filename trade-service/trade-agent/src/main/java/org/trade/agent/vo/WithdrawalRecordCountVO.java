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
package org.trade.agent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.WithdrawalRecordEntity;

import java.math.BigDecimal;

/**
 * 提现记录表 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class WithdrawalRecordCountVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "总转入佣金")
	private BigDecimal totalWithdrawnCommission;

	@ApiModelProperty(value = "未提现佣金")
	private BigDecimal unWithdrawnCommission;

	@ApiModelProperty(value = "已提现佣金")
	private BigDecimal withdrawnCommission;

	public WithdrawalRecordCountVO() {
		this.unWithdrawnCommission = BigDecimal.ZERO;
		this.withdrawnCommission = BigDecimal.ZERO;
		this.totalWithdrawnCommission=BigDecimal.ZERO;
	}

}
