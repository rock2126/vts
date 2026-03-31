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
 * Created by lwb on 2024/8/31.
 */
@Data
@Schema(description = "客户统计", description = "客户统计报表")
public class StatFristAUserVO {

	@Schema(description = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@Schema(description = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@Schema(description = "名称")
	private String name;

	@Schema(description = "所属客服")
	private String customerServer;

	@Schema(description = "开户渠道")
	private String code;

	@Schema(description = "入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@Schema(description = "总出入金次数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal depositCount;

	@Schema(description = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@Schema(description = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@Schema(description = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@Schema(description = "总出金次数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalCount;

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
	private Date fristATime;

	@Schema(description = "首次入金金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal fristAMoney;

	@Schema(description = "入金方式")
	private String payType;

	@Schema(description = "支付渠道")
	private String payChannel;

	@Schema(description = "上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastVisitedTime;

	@Schema(description = "组别")
	private String groupName;

	@Schema(description = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@Schema(description = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
