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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 充提提币订单回调日志表 视图实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
public class CallbackWithdrawalLogDTO {
	private static final long serialVersionUID = 1L;
	@ApiModelProperty("签名")
	private String sign;

	@ApiModelProperty("时间戳")
	private String timestamp;

	@ApiModelProperty("随机数")
	private String nonce;

	@ApiModelProperty("memo、tag等上链信息，仅Ton、Xrp支持")
	private String memo;

	@ApiModelProperty("链编号")
	private String chain_id;

	@ApiModelProperty("项目ID")
	private String pid;

	@ApiModelProperty("系统流水（订单号）")
	private String cid;

	@ApiModelProperty("代币编号")
	private String token_id;

	@ApiModelProperty("币种")
	private String currency;

	@ApiModelProperty("区块高度")
	private String block_height;

	@ApiModelProperty("区块时间")
	private String block_time;

	@ApiModelProperty("2签名驳回 4审批驳回 6交易成功 7交易失败")
	private Integer status;

	@ApiModelProperty("金额")
	private String amount;

	@ApiModelProperty("地址")
	private String address;

	@ApiModelProperty("交易hash")
	private String txid;

	@ApiModelProperty("调用方业务编号ID")
	private String third_party_id;

	@ApiModelProperty("备注")
	private String remark;
}
