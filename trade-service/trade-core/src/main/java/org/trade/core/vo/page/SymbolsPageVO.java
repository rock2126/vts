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
package org.trade.core.vo.page;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.vo.SymbolConfVO;
import org.trade.market.vo.SymbolNewTickerVO;
//import org.trade.market.vo.SymbolNewTickerVO;

/**
 * 交易品种 视图实体类
 *
 * @author trade
 * @since 2024-04-24
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SymbolsPageVO extends SymbolsEntity {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@Schema(description = "账户组ID")
	private Long accountGroupId;

	@Schema(description = "品种配置")
	private SymbolConfEntity symbolConf;

	@Schema(description = "最新Ticker")
	private SymbolNewTickerVO symbolNewTicker;

	@Schema(description = "最新行情")
	private JSONObject symbolNewPrice;

	@Schema(description = "已收盘交易日的最后双边报价，仅展示")
	private JSONObject symbolClosingQuote;
}
