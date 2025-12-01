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

import io.swagger.annotations.ApiModelProperty;
import org.trade.market.entity.DatasourceEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 行情源配置 视图实体类
 *
 * @author BladeX
 * @since 2025-03-31
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DatasourceVO extends DatasourceEntity {
	private static final long serialVersionUID = 1L;

	/** 行情源订阅品种 */
	@ApiModelProperty(value = "行情源订阅品种")
	private List<String> subSymbols;

}
