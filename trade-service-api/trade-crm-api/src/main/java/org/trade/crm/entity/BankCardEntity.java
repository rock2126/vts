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
package org.trade.crm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.crm.enums.BankCardType;
import org.trade.crm.enums.ExamineStatus;

import java.io.Serializable;

/**
 * 银行卡 实体类
 *
 * @author trade
 * @since 2024-05-11
 */
@Data
@TableName("crm_bank_card")
@Schema(description = "BankCard对象", description = "银行卡")
public class BankCardEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 客户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "客户ID")
	private Long clientId;
	/**
	 * 银行卡类型
	 */
	@Schema(description = "银行卡类型")
	private BankCardType bankCardType;
	/**
	 * 银行名称
	 */
	@Schema(description = "银行名称")
	private String bankName;
	/**
	 * 银行卡号
	 */
	@Schema(description = "银行卡号")
	private String bankCardCode;
	/**
	 * 开户行
	 */
	@Schema(description = "开户行")
	private String createBank;
	/**
	 * 持卡人
	 */
	@Schema(description = "持卡人")
	private String holder;
	/**
	 * 认证图片
	 */
	@Schema(description = "认证图片")
	private String authImgsUrl;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private ExamineStatus status;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	private Date createdTime;
	/**
	 * 审核人ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "审核人ID")
	private Long auditUserId;
	/**
	 * 审核时间
	 */
	@Schema(description = "审核时间")
	private Date auditTime;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除")
	private Boolean isDeleted;

}
