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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.crm.enums.BankCardType;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 银行卡 提交审核
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@ApiModel(value = "BankCard对象", description = "银行卡提交审核")
public class BankCardSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 银行卡类型
	 */
	@NotNull(message = "{param.not_null}")
	@ApiModelProperty(value = "银行卡类型", required = true)
	private BankCardType bankCardType;
	/**
	 * 银行名称
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "银行名称", required = true)
	private String bankName;
	/**
	 * 银行卡号
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "银行卡号", required = true)
	private String bankCardCode;
	/**
	 * 开户行
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "开户行", required = true)
	private String createBank;
	/**
	 * 持卡人
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "持卡人", required = true)
	private String holder;
	/**
	 * 认证图片
	 */
	@NotBlank(message = "{param.not_null}")
	@ApiModelProperty(value = "认证图片", required = true)
	private String authImgsUrl;

}
