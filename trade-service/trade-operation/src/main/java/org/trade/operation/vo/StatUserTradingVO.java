package org.trade.operation.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/8/3.
 */
@Data
@Schema(description = "用户交易排行", description = "用户交易排行")
public class StatUserTradingVO {

	@Schema(description = "用户排名")
	@ExcelProperty("用户排名")
	private Integer rank;

	@Schema(description = "用户ID")
	@ExcelProperty("用户ID")
	private String clientId;

	@Schema(description = "用户名")
	@ExcelProperty("用户名")
	private String account;

	@Schema(description = "真名")
	@ExcelProperty("真名")
	private String realName;


	@Schema(description = "姓")
	private String lastName;

	@Schema(description = "名字")
	private String firstName;

	@Schema(description = "入金")
	@ExcelProperty("入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@Schema(description = "出金")
	@ExcelProperty("出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@Schema(description = "出金退回")
	@ExcelProperty("出金退回")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalBack;


	@Schema(description = "净入金")
	@ExcelProperty("净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@Schema(description = "交易量")
	@ExcelProperty("交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal volume;

	@Schema(description = "盈亏金额")
	@ExcelProperty("盈亏金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "余额")
	@ExcelProperty("余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal availableBalance;

	@Schema(description = "资金利用率")
	@ExcelProperty("资金利用率")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal ratio;

	@Schema(description = "创建时间")
	@ExcelProperty("创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "渠道ID")
	@ExcelProperty("渠道ID")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal channelId;

	@Schema(description = "首充时间")
	@ExcelProperty("首充时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date fastATime;

	@Schema(description = "最后交易时间")
	@ExcelProperty("最后交易时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastTradeTime;


	@Schema(description = "首充金额")
	@ExcelProperty("首充金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal fastAMoney;

	@Schema(description = "占用保证金")
	@ExcelProperty("占用保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;
}
