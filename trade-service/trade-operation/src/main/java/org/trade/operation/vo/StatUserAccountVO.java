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
 * Created by lwb on 2024/10/21.
 */
@Data
@ApiModel(value = "客户账户统计", description = "客户统计报表")
public class StatUserAccountVO {

	@ApiModelProperty(value = "账户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long tradeAccountId;

	@ApiModelProperty(value = "用户ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long clientId;

	@ApiModelProperty(value = "账号")
	private String account;

	@ApiModelProperty(value = "用户名")
	private String name;

	@ApiModelProperty(value = "组ID")
	private String accountGroupId;

	@ApiModelProperty(value = "组别")
	private String groupCode;

	@ApiModelProperty(value = "组名称")
	private String groupName;

	@ApiModelProperty(value = "创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;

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

	@ApiModelProperty(value = "净入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netIncome;

	@ApiModelProperty(value = "交易量")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal tradingVolume;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

	@ApiModelProperty(value = "基础保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderBaseMargin;
}
