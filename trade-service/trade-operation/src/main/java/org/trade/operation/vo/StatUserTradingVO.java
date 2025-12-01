package org.trade.operation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/8/3.
 */
@Data
@ApiModel(value = "用户交易排行", description = "用户交易排行")
public class StatUserTradingVO {

	@ApiModelProperty(value = "用户排名")
	@ExcelProperty("用户排名")
	private Integer rank;

	@ApiModelProperty(value = "用户ID")
	@ExcelProperty("用户ID")
	private String clientId;

	@ApiModelProperty(value = "用户名")
	@ExcelProperty("用户名")
	private String account;

	@ApiModelProperty(value = "真名")
	@ExcelProperty("真名")
	private String realName;


	@ApiModelProperty(value = "姓")
	private String lastName;

	@ApiModelProperty(value = "名字")
	private String firstName;

	@ApiModelProperty(value = "入金")
	@ExcelProperty("入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@ApiModelProperty(value = "出金")
	@ExcelProperty("出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@ApiModelProperty(value = "出金退回")
	@ExcelProperty("出金退回")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalBack;


	@ApiModelProperty(value = "净入金")
	@ExcelProperty("净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@ApiModelProperty(value = "交易量")
	@ExcelProperty("交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@ApiModelProperty(value = "盈亏金额")
	@ExcelProperty("盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "余额")
	@ExcelProperty("余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal availableBalance;

	@ApiModelProperty(value = "资金利用率")
	@ExcelProperty("资金利用率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal ratio;

	@ApiModelProperty(value = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@ApiModelProperty(value = "渠道ID")
	@ExcelProperty("渠道ID")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal channelId;

	@ApiModelProperty(value = "首充时间")
	@ExcelProperty("首充时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date fastATime;

	@ApiModelProperty(value = "最后交易时间")
	@ExcelProperty("最后交易时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastTradeTime;


	@ApiModelProperty(value = "首充金额")
	@ExcelProperty("首充金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal fastAMoney;

	@ApiModelProperty(value = "占用保证金")
	@ExcelProperty("占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;
}
