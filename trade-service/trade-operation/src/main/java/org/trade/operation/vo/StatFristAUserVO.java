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
 * Created by lwb on 2024/8/31.
 */
@Data
@ApiModel(value = "客户统计", description = "客户统计报表")
public class StatFristAUserVO {

	@ApiModelProperty(value = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "名称")
	private String name;

	@ApiModelProperty(value = "所属客服")
	private String customerServer;

	@ApiModelProperty(value = "开户渠道")
	private String code;

	@ApiModelProperty(value = "入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal deposit;

	@ApiModelProperty(value = "总出入金次数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal depositCount;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawal;

	@ApiModelProperty(value = "总出金次数")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal withdrawalCount;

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
	private Date fristATime;

	@ApiModelProperty(value = "首次入金金额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal fristAMoney;

	@ApiModelProperty(value = "入金方式")
	private String payType;

	@ApiModelProperty(value = "支付渠道")
	private String payChannel;

	@ApiModelProperty(value = "上次上线时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date lastVisitedTime;

	@ApiModelProperty(value = "组别")
	private String groupName;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
