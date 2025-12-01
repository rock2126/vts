package org.trade.operation.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.serialize.BigDecimalSerialize;

import java.math.BigDecimal;

/**
 * Created by lwb on 2024/9/1.
 */
@Data
@ApiModel(value = "crm首页统计", description = "crm首页统计")
public class StatCrmMoneyVO {

	@ApiModelProperty(value = "注册人数")
	private Integer regUserCount;

	@ApiModelProperty(value = "入金人数")
	private Integer depositUserCount;

	@ApiModelProperty(value = "登录活跃")
	private Integer loginUserCount;

	@ApiModelProperty(value = "交易活跃")
	private Integer activeUserCount;

	@ApiModelProperty(value = "总入金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "总出金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal totalWithdraw;

	@ApiModelProperty(value = "净值")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal netValue;

	@ApiModelProperty(value = "保证金")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal orderMargin;

	@ApiModelProperty(value = "盈亏")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal profit;

	@ApiModelProperty(value = "手续费")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal handlingFees;

	@ApiModelProperty(value = "隔夜利息")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal interestFees;

	@ApiModelProperty(value = "总余额")
	@JsonSerialize(using = BigDecimalSerialize.class)
	private BigDecimal money;

}
