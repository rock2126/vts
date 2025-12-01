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
package org.trade.agent.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.agent.entity.WithdrawalRecordEntity;
import org.trade.agent.enums.WithdrawalAuditEnum;

import javax.validation.constraints.NotNull;

/**
 * 提现记录表 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class WithdrawalRecordAuditDTO{
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@NotNull(message = "{param.not_null}")
	private Long id;

	@ApiModelProperty(value = "状态")
	@NotNull(message = "{param.not_null}")
	private WithdrawalAuditEnum status;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "用户ID",hidden = true)
	private Long userId;

}
