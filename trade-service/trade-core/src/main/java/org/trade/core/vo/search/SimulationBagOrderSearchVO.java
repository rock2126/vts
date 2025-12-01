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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.utils.OrderByUtil;
import org.springframework.format.annotation.DateTimeFormat;
import org.trade.core.enums.BagOrderStatus;
import org.trade.core.enums.MarginType;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.TradeDirection;

import javax.validation.constraints.Pattern;
import java.io.Serializable;
import java.util.Date;

/**
 * BagOrder搜索对象
 *
 * @author wynn
 * @since 2024-04-24
 */
@Data
@ApiModel(value = "BagOrder搜索对象", description = "BagOrder搜索对象")
public class SimulationBagOrderSearchVO extends  BagOrderSearchVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "订单类型0真实，1模拟", hidden = true)
	private Integer orderType = 1;
}
