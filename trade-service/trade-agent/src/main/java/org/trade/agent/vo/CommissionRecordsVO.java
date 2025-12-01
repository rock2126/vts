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

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import org.trade.agent.entity.CommissionRecordsEntity;
import org.springblade.core.tool.node.INode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

/**
 * 代理商返佣记录表 视图实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CommissionRecordsVO extends CommissionRecordsEntity {
	private static final long serialVersionUID = 1L;
	@ApiModelProperty(value = "预计结算时间")
	private Date estimatedSettlementTime;

	@ApiModelProperty(value = "名(名字)")
	private String firstName;

	@ApiModelProperty(value = "姓")
	private String lastName;
}
