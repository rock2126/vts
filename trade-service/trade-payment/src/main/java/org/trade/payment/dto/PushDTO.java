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
package org.trade.payment.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.payment.enums.DOrdrderSatusEnum;

/**
 * 充提提币订单回调日志表 视图实体类
 *
 * @author sam
 * @since 2024-12-12
 */
@Data
public class PushDTO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("订单号")
	private String orderNo;

	@ApiModelProperty("订单状态")
	private DOrdrderSatusEnum status;



}
