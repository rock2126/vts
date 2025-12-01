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
package org.trade.market.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.trade.market.enums.ConnectStatus;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;

import java.io.Serializable;

/**
 * 行情源配置 实体类
 *
 * @author BladeX
 * @since 2025-03-31
 */
@Data
@TableName("market_datasource")
@ApiModel(value = "Datasource对象", description = "行情源配置")
public class DatasourceEntity implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 数据源名称
	 */
	@ApiModelProperty(value = "数据源名称")
	private String name;
	/**
	 * 数据源代码
	 */
	@ApiModelProperty(value = "数据源代码")
	private String code;
	/**
	 * 数据源类型
	 */
	@ApiModelProperty(value = "数据源类型")
	private MarketDsEnum dsType;
	/**
	 * 连接状态
	 */
	@ApiModelProperty(value = "连接状态")
	private ConnectStatus connectStatus;
	/**
	 * 应用品种
	 */
	@ApiModelProperty(value = "应用品种")
	private String symbols;
	/**
	 * 上次连接时间
	 */
	@ApiModelProperty(value = "上次连接时间")
	private Date lastConnectTime;
	/**
	 * 优先级排序
	 */
	@ApiModelProperty(value = "优先级排序")
	private Integer sort;
	/**
	 * 配置信息
	 */
	@ApiModelProperty(value = "配置信息")
	private String confInfo;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private UsableStatus status;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;

}
