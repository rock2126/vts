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
package org.trade.core.vo.search;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.core.enums.SymbolCalculationType;
import org.trade.core.enums.UsableStatus;

import java.io.Serializable;

/**
 * Symbols搜索对象
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@Schema(description = "Symbols搜索对象", description = "Symbols搜索对象")
public class SymbolsSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 品种名称
	 */
	@Schema(description = "品种名称")
	private String symbol;
	/**
	 * 品种组ID
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "品种组ID")
	private Long symbolGroupId;
	/**
	 * 交易-计算类型
	 */
	@Schema(description = "交易-计算类型")
	private SymbolCalculationType calculationType;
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
}
