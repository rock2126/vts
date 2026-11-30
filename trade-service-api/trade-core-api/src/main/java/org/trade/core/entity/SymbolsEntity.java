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
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.lang.Boolean;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.core.enums.UsableStatus;

import org.trade.core.enums.BookType;

import java.io.Serializable;

/**
 * 交易品种 实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@TableName("trade_symbols")
@Schema(description = "Symbols对象")
public class SymbolsEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

	/**
	 * 品种名称
	 */
	@Schema(description = "品种名称")
	private String symbol;
	/**
	 * 别名
	 */
	@Schema(description = "别名")
	private String alias;
	/**
	 * 品种组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组ID")
	private Long symbolGroupId;
	/**
	 * 品种配置ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组配置ID")
	private Long symbolConfId;
	/**
	 * 订阅Symbol
	 */
	@Schema(description = "订阅Symbol")
	private String subSymbol;
	/**
	 * 品种小数位
	 */
	@Schema(description = "品种小数位")
	private Integer symbolDecimal;
	/**
	 * 分类
	 */
	@Schema(description = "分类")
	private String classify;
	/**
	 * 图标
	 */
	@Schema(description = "图标")
	private String imgUrl;
	/**
	 * 状态
	 */
	@Schema(description = "状态")
	private UsableStatus status;
	/**
	 * 备注
	 */
	@Schema(description = "备注")
	private String remark;
	/**
	 * 是否删除
	 */
//	@JsonIgnore
	@Schema(description = "是否删除", hidden = true)
	private Boolean isDeleted;

	// ============================= A-Book 品种维度路由覆盖 ===========================

	/**
	 * 品种级别 Book 类型，覆盖账户组配置（null = 继承账户组配置）
	 */
	@Schema(description = "Book 类型 A=A-Book B=B-Book（null=继承账户组）")
	@JsonInclude(JsonInclude.Include.NON_NULL)
	private BookType bookType;

	/**
	 * 品种级别对冲数据源，覆盖账户组配置（null = 继承账户组配置）
	 */
	@Schema(description = "对冲数据源编码（null=继承账户组）")
	private String hedgeDatasource;

}
