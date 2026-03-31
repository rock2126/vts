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
package org.trade.core.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;
import java.lang.Boolean;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.AccountStatus;
import org.trade.core.enums.UsableStatus;
import org.trade.core.serialize.BigDecimalSerialize;

import java.io.Serializable;

/**
 * 交易账户 实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@TableName("trade_account")
@Schema(description = "Account对象", description = "交易账户")
public class AccountEntity implements Serializable {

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
	 * 账户组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户组ID")
	private Long accountGroupId;
	/**
	 * 名称
	 */
	@Schema(description = "名称")
	private String name;
	/**
	 * 余额
	 */
	@JsonSerialize(using = BigDecimalSerialize.class)
	@Schema(description = "余额")
	private BigDecimal money;
	/**
	 * 货币单位
	 */
	@Schema(description = "货币单位")
	private String currencyUnit;
	/**
	 * 保证金
	 */
	@Schema(description = "保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal margin;
	/**
	 * 逐仓保证金
	 */
	@Schema(description = "逐仓保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal isolatedMargin;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private AccountStatus status;
	/**
	 * 启用交易
	 */
	@Schema(description = "启用交易")
	private Boolean isTrade;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 最近访问
	 */
	@Schema(description = "最近访问")
	private Date lastVisitedTime;
	/**
	 * 创建时间
	 */
	@Schema(description = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
	/**
	 * 是否删除
	 */
	@JsonIgnore
	@Schema(description = "是否删除", hidden = true)
	private Boolean isDeleted;

}
