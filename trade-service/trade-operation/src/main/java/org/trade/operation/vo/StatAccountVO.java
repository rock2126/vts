package org.trade.operation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/8/26.
 */
@Data
@ApiModel(value = "客户统计", description = "客户统计报表")
public class StatAccountVO {

//	@ApiModelProperty(value = "账户ID")
//	@JsonSerialize(using = ToStringSerializer.class)
//	private Long tradeAccountId;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "账号")
	private String account;

	@ApiModelProperty(value = "姓(姓氏)")
	private String lastName;

	@ApiModelProperty(value = "名(名字)")
	private String firstName;

	@ApiModelProperty(value = "真名")
	private String realName;

	@ApiModelProperty(value = "渠道ID")
	private String channelId;

	@ApiModelProperty(value = "入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@ApiModelProperty(value = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalBack;

	@ApiModelProperty(value = "净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@ApiModelProperty(value = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "首次入金时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@ApiModelProperty(value = "最后交易时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastTradeTime;

	@ApiModelProperty(value = "上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

//	@ApiModelProperty(value = "组别")
//	private String groupCode;
//
//	@ApiModelProperty(value = "组名称")
//	private String groupName;
//
//	@ApiModelProperty(value = "保证金")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal margin;
//
//	@ApiModelProperty(value = "逐仓保证金")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal isolatedMargin;
//
//	@ApiModelProperty(value = "交易单位")
//	private String currencyUnit;
}
