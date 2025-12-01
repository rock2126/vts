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
package org.trade.crm.vo.search;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.enums.ExamineStatus;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 客户 视图实体类
 *
 * @author trade
 * @since 2024-05-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClientSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户ID")
	private Long clientId;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID")
	private Long tradeAccountId;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户组ID")
	private String accountGroupId;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户组ID列表",hidden = true)
	private List<Long> accountGroupIdList;

	/**
	 * 客户登录账号
	 */
	@ApiModelProperty(value = "客户登录账号")
	private String userAccount;

	/**
	 * 是否绑定银行卡
	 */
	@ApiModelProperty(value = "是否绑定银行卡")
	private Boolean isBankcardBind;
	/**
	 * 是否基础认证
	 */
	@ApiModelProperty(value = "是否基础认证")
	private Boolean isBaseAuth;
	/**
	 * 是否KYC认证
	 */
	@ApiModelProperty(value = "是否KYC认证")
	private Boolean isKycAuth;

	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String name;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;

	@ApiModelProperty(value = "用户UID")
	private String account;


	@ApiModelProperty(value = "手机")
	private String phone;

	@ApiModelProperty(value = "邮箱或手机")
	private String emailOrPhone;

	@ApiModelProperty(value = "状态")
	private ExamineStatus status;

	@ApiModelProperty(value = "业务线")
	private String groupName;


	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "注册开始时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "注册结束时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
}
