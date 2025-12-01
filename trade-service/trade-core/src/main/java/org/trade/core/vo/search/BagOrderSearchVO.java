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
 * @author trade
 * @since 2024-04-24
 */
@Data
@ApiModel(value = "BagOrder搜索对象", description = "BagOrder搜索对象")
public class BagOrderSearchVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 客户登录账号
	 */
	@ApiModelProperty(value = "客户UID")
	private String userAccount;
	/**
	 * 客户ID
	 */
	@Pattern(regexp = "^(?:\\d+)?$", message = "{validate.correct_id}")
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "客户ID")
	private String clientId;
	/**
	 * 交易账户ID
	 */
	@Pattern(regexp = "^(?:\\d+)?$", message = "{validate.correct_id}")
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "交易账户ID")
	private String accountId;
	/**
	 * 持仓订单号ID
	 */
	@Pattern(regexp = "^(?:\\d+)?$", message = "{validate.correct_id}")
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "持仓订单号ID")
	private String bagOrderId;
	/**
	 * 交易品种
	 */
	@ApiModelProperty(value = "交易品种")
	private String symbol;
	/**
	 * 订单模式
	 */
	@ApiModelProperty(value = "订单模式")
	private OrderMode mode;
	/**
	 * 订单方向
	 */
	@ApiModelProperty(value = "订单方向")
	private TradeDirection buySell;
	/**
	 * 保证金类型
	 */
	@ApiModelProperty(value = "保证金类型")
	private MarginType marginType;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private BagOrderStatus status;

	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date endTime;
	/**
	 * 持仓时间（秒）
	 */
	@ApiModelProperty(value = "持仓时间（秒）")
	private Integer bagOrderTime;

	/**
	 * 排序字段
	 */
	@ApiModelProperty(value = "排序字段")
	private String orderByField;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private OrderByUtil.OrderBy orderBy;

	@ApiModelProperty(value = "是否模拟，false真实，true模拟")
	private Boolean isSimulate;

	@ApiModelProperty(value = "邮箱或者手机号")
	private String emailOrPhone;
}
