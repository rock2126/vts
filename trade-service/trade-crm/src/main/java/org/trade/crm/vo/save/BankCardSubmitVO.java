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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.crm.enums.BankCardType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 银行卡 提交审核
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@Schema(description = "BankCard对象", description = "银行卡提交审核")
public class BankCardSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 银行卡类型
	 */
	@NotNull(message = "{param.not_null}")
	@Schema(description = "银行卡类型", requiredMode = Schema.RequiredMode.REQUIRED)
	private BankCardType bankCardType;
	/**
	 * 银行名称
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "银行名称", requiredMode = Schema.RequiredMode.REQUIRED)
	private String bankName;
	/**
	 * 银行卡号
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "银行卡号", requiredMode = Schema.RequiredMode.REQUIRED)
	private String bankCardCode;
	/**
	 * 开户行
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "开户行", requiredMode = Schema.RequiredMode.REQUIRED)
	private String createBank;
	/**
	 * 持卡人
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "持卡人", requiredMode = Schema.RequiredMode.REQUIRED)
	private String holder;
	/**
	 * 认证图片
	 */
	@NotBlank(message = "{param.not_null}")
	@Schema(description = "认证图片", requiredMode = Schema.RequiredMode.REQUIRED)
	private String authImgsUrl;

}
