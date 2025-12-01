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

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.CertificateSatusEnum;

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
@ApiModel(value = "DepositOrderReviewDTO", description = "DepositOrderReviewDTO")
public class DepositOrderReviewDTO {

	@ApiModelProperty(value ="主键ID")
	@NotNull(message = "{param.not_null}")
	private Long id;

	@ApiModelProperty(value = "实际转入金额")
	private BigDecimal actualAmount;

	@ApiModelProperty(value = "审核状态:SUBMIT/未提交,NOSUBMIT/已提交,PASS/审核通过,FAIL/审核失败")
	@NotNull(message = "{param.not_null}")
	private CertificateSatusEnum certificateStatus;

	@ApiModelProperty(value = "凭证图片，多个图标逗号隔开")
	private String certificateUrl;

	@ApiModelProperty(value = "备注信息")
	private String remark;

}
