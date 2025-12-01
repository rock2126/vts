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

/**
 * 用户出金地址管理表 视图实体类
 *
 * @author sam
 * @since 2024-12-11
 */
@Data
@ApiModel(value = "WithdrawalAddressPageVO对象", description = "提币地址")
public class WithdrawalAddressPageVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "提币地址ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;

	@ApiModelProperty(value = "提币地址")
	private String address;

	@ApiModelProperty(value = "币种（USDT）")
	private String symbol;

	@ApiModelProperty(value = "渠道显示名称（ERC20）")
	private String channelName;

	@ApiModelProperty(value = "支付通道编号")
	private String channelNo;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "渠道ID")
	private Long channelId;;

	@ApiModelProperty(value = "渠道图标URL地址")
	private String channelIcon;

	@ApiModelProperty(value = "说明")
	private String remark;

}
