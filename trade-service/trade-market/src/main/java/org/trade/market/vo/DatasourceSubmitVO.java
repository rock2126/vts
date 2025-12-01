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
package org.trade.market.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.market.entity.DatasourceEntity;
import org.trade.market.enums.MarketDsEnum;
import org.trade.market.enums.UsableStatus;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 行情源配置 视图实体类
 *
 * @author BladeX
 * @since 2025-03-31
 */
@Data
@ApiModel(value = "行情源配置", description = "行情源配置")
public class DatasourceSubmitVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	private Long id;

	/**
	 * 数据源名称
	 */
	@ApiModelProperty(value = "数据源名称")
	private String name;
	/**
	 * 数据源类型
	 */
	@NotNull
	@ApiModelProperty(value = "数据源类型")
	private MarketDsEnum dsType;
	/**
	 * 应用品种
	 */
	@ApiModelProperty(value = "应用品种")
	private String symbols;

//	/**
//	 * 优先级排序 默认
//	 */
//	@ApiModelProperty(value = "优先级排序")
//	private Integer sort;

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

//	/**
//	 * 状态 默认启动
//	 */
//	@ApiModelProperty(value = "状态")
//	private UsableStatus status;

}
