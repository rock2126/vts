package org.trade.operation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by lwb on 2024/8/26.
 */
@Data
@Schema(description = "客户统计", description = "客户统计报表")
public class StatAccountVO {

//	@Schema(description = "账户ID")
//	@JsonSerialize(using = ToStringSerializer.class)
//	private Long tradeAccountId;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "账号")
	private String account;

	@Schema(description = "姓(姓氏)")
	private String lastName;

	@Schema(description = "名(名字)")
	private String firstName;

	@Schema(description = "真名")
	private String realName;

	@Schema(description = "渠道ID")
	private String channelId;

	@Schema(description = "入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@Schema(description = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalBack;

	@Schema(description = "净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@Schema(description = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@Schema(description = "注册时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

	@Schema(description = "首次入金时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date firstAtime;

	@Schema(description = "最后交易时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastTradeTime;

	@Schema(description = "上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastLoginTime;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

//	@Schema(description = "组别")
//	private String groupCode;
//
//	@Schema(description = "组名称")
//	private String groupName;
//
//	@Schema(description = "保证金")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal margin;
//
//	@Schema(description = "逐仓保证金")
//	@JsonSerialize(using = BigDecimalSerialize.class)
//	private BigDecimal isolatedMargin;
//
//	@Schema(description = "交易单位")
//	private String currencyUnit;
}
